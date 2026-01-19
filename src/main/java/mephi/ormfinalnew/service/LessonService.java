package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Lesson;
import mephi.ormfinalnew.entity.Module;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.LessonRepository;
import mephi.ormfinalnew.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class LessonService {
    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;

    public LessonService(LessonRepository lessonRepository, ModuleRepository moduleRepository) {
        this.lessonRepository = lessonRepository;
        this.moduleRepository = moduleRepository;
    }

    public Lesson findById(Long id) {
        return lessonRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Lesson", id));
    }

    public Lesson findByIdWithAssignments(Long id) {
        return lessonRepository.findByIdWithAssignments(id)
            .orElseThrow(() -> new EntityNotFoundException("Lesson", id));
    }

    public List<Lesson> findAll() {
        return lessonRepository.findAll();
    }

    public List<Lesson> findByModuleId(Long moduleId) {
        return lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId);
    }

    public List<Lesson> findByModuleIdOrdered(Long moduleId) {
        return lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId);
    }

    public List<Lesson> findByCourseIdOrdered(Long courseId) {
        return lessonRepository.findByCourseIdOrdered(courseId);
    }

    @Transactional
    public Lesson create(Long moduleId, String title, String content, String videoUrl) {
        Module module = moduleRepository.findById(moduleId)
            .orElseThrow(() -> new EntityNotFoundException("Module", moduleId));

        List<Lesson> existingLessons = lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId);
        int newOrderIndex = existingLessons.isEmpty() ? 1 : existingLessons.size() + 1;

        Lesson lesson = Lesson.builder()
            .module(module)
            .title(title)
            .content(content)
            .videoUrl(videoUrl)
            .orderIndex(newOrderIndex)
            .build();

        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson createAtPosition(Long moduleId, String title, String content, String videoUrl, Integer orderIndex) {
        Module module = moduleRepository.findById(moduleId)
            .orElseThrow(() -> new EntityNotFoundException("Module", moduleId));

        List<Lesson> existingLessons = lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId);
        for (Lesson l : existingLessons) {
            if (l.getOrderIndex() >= orderIndex) {
                l.setOrderIndex(l.getOrderIndex() + 1);
                lessonRepository.save(l);
            }
        }

        Lesson lesson = Lesson.builder()
            .module(module)
            .title(title)
            .content(content)
            .videoUrl(videoUrl)
            .orderIndex(orderIndex)
            .build();

        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson save(Lesson lesson) {
        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson updateTitle(Long lessonId, String newTitle) {
        Lesson lesson = findById(lessonId);
        lesson.setTitle(newTitle);

        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson updateContent(Long lessonId, String newContent) {
        Lesson lesson = findById(lessonId);
        lesson.setContent(newContent);

        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson updateVideoUrl(Long lessonId, String newVideoUrl) {
        Lesson lesson = findById(lessonId);
        lesson.setVideoUrl(newVideoUrl);

        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson update(Long lessonId, String title, String content, String videoUrl) {
        Lesson lesson = findById(lessonId);

        if (title != null) {
            lesson.setTitle(title);
        }

        if (content != null) {
            lesson.setContent(content);
        }

        if (videoUrl != null) {
            lesson.setVideoUrl(videoUrl);
        }

        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson moveToPosition(Long lessonId, Integer newOrderIndex) {
        Lesson lesson = findById(lessonId);
        Long moduleId = lesson.getModule().getId();
        Integer currentIndex = lesson.getOrderIndex();

        if (currentIndex.equals(newOrderIndex)) {
            return lesson;
        }

        List<Lesson> lessons = lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId);

        if (newOrderIndex < currentIndex) {
            for (Lesson l : lessons) {
                if (l.getOrderIndex() >= newOrderIndex && l.getOrderIndex() < currentIndex) {
                    l.setOrderIndex(l.getOrderIndex() + 1);
                    lessonRepository.save(l);
                }
            }
        }
        else {
            for (Lesson l : lessons) {
                if (l.getOrderIndex() > currentIndex && l.getOrderIndex() <= newOrderIndex) {
                    l.setOrderIndex(l.getOrderIndex() - 1);
                    lessonRepository.save(l);
                }
            }
        }

        lesson.setOrderIndex(newOrderIndex);

        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson moveToModule(Long lessonId, Long newModuleId) {
        Lesson lesson = findById(lessonId);
        Module newModule = moduleRepository.findById(newModuleId)
            .orElseThrow(() -> new EntityNotFoundException("Module", newModuleId));

        List<Lesson> targetLessons = lessonRepository.findByModuleIdOrderByOrderIndexAsc(newModuleId);
        int newOrderIndex = targetLessons.isEmpty() ? 1 : targetLessons.size() + 1;

        Long oldModuleId = lesson.getModule().getId();
        List<Lesson> oldModuleLessons = lessonRepository.findByModuleIdOrderByOrderIndexAsc(oldModuleId);

        int removedIndex = lesson.getOrderIndex();
        for (Lesson l : oldModuleLessons) {
            if (l.getOrderIndex() > removedIndex) {
                l.setOrderIndex(l.getOrderIndex() - 1);
                lessonRepository.save(l);
            }
        }

        lesson.setModule(newModule);
        lesson.setOrderIndex(newOrderIndex);

        return lessonRepository.save(lesson);
    }

    @Transactional
    public void reorderLessons(Long moduleId, List<Long> lessonIdsInOrder) {
        List<Lesson> lessons = lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId);

        Map<Long, Lesson> lessonMap = new HashMap<>();
        for (Lesson l : lessons) {
            lessonMap.put(l.getId(), l);
        }

        int index = 1;
        for (Long lessonId : lessonIdsInOrder) {
            Lesson lesson = lessonMap.get(lessonId);
            if (lesson != null) {
                lesson.setOrderIndex(index++);
                lessonRepository.save(lesson);
            }
        }
    }

    @Transactional
    public void delete(Long id) {
        Lesson lesson = findByIdWithAssignments(id);

        if (!lesson.getAssignments().isEmpty()) {
            throw new BusinessRuleException(
                "Cannot delete lesson with existing assignments. " +
                "Please delete all assignments first."
            );
        }

        lessonRepository.deleteById(id);
    }

    @Transactional
    public void forceDelete(Long id) {
        if (!lessonRepository.existsById(id)) {
            throw new EntityNotFoundException("Lesson", id);
        }

        lessonRepository.deleteById(id);
    }

    public long count() {
        return lessonRepository.count();
    }

    public long countByModuleId(Long moduleId) {
        return lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId).size();
    }

    public int getAssignmentCount(Long lessonId) {
        Lesson lesson = findByIdWithAssignments(lessonId);

        return lesson.getAssignments().size();
    }
}
