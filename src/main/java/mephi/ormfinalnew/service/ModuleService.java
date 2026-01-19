package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Course;
import mephi.ormfinalnew.entity.Module;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.CourseRepository;
import mephi.ormfinalnew.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ModuleService {
    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;

    public ModuleService(ModuleRepository moduleRepository, CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
    }

    public Module findById(Long id) {
        return moduleRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Module", id));
    }

    public Module findByIdWithLessons(Long id) {
        return moduleRepository.findByIdWithLessons(id)
            .orElseThrow(() -> new EntityNotFoundException("Module", id));
    }

    public Module findByIdWithQuiz(Long id) {
        return moduleRepository.findByIdWithQuiz(id)
            .orElseThrow(() -> new EntityNotFoundException("Module", id));
    }

    public List<Module> findAll() {
        return moduleRepository.findAll();
    }

    public List<Module> findByCourseId(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
    }

    public List<Module> findByCourseIdOrdered(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
    }

    @Transactional
    public Module create(Long courseId, String title, String description) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new EntityNotFoundException("Course", courseId));

        Integer maxOrderIndex = moduleRepository.findMaxOrderIndexByCourseId(courseId).orElse(null);
        int newOrderIndex = (maxOrderIndex != null) ? maxOrderIndex + 1 : 1;

        Module module = Module.builder()
            .course(course)
            .title(title)
            .description(description)
            .orderIndex(newOrderIndex)
            .build();

        return moduleRepository.save(module);
    }

    @Transactional
    public Module createAtPosition(Long courseId, String title, String description, Integer orderIndex) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new EntityNotFoundException("Course", courseId));

        List<Module> existingModules = moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        for (Module m : existingModules) {
            if (m.getOrderIndex() >= orderIndex) {
                m.setOrderIndex(m.getOrderIndex() + 1);
                moduleRepository.save(m);
            }
        }

        Module module = Module.builder()
            .course(course)
            .title(title)
            .description(description)
            .orderIndex(orderIndex)
            .build();

        return moduleRepository.save(module);
    }

    @Transactional
    public Module save(Module module) {
        return moduleRepository.save(module);
    }

    @Transactional
    public Module updateTitle(Long moduleId, String newTitle) {
        Module module = findById(moduleId);
        module.setTitle(newTitle);

        return moduleRepository.save(module);
    }

    @Transactional
    public Module updateDescription(Long moduleId, String newDescription) {
        Module module = findById(moduleId);
        module.setDescription(newDescription);

        return moduleRepository.save(module);
    }

    @Transactional
    public Module moveToPosition(Long moduleId, Integer newOrderIndex) {
        Module module = findById(moduleId);
        Long courseId = module.getCourse().getId();
        Integer currentIndex = module.getOrderIndex();

        if (currentIndex.equals(newOrderIndex)) {
            return module;
        }

        List<Module> modules = moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);

        if (newOrderIndex < currentIndex) {
            for (Module m : modules) {
                if (m.getOrderIndex() >= newOrderIndex && m.getOrderIndex() < currentIndex) {
                    m.setOrderIndex(m.getOrderIndex() + 1);
                    moduleRepository.save(m);
                }
            }
        }
        else {
            for (Module m : modules) {
                if (m.getOrderIndex() > currentIndex && m.getOrderIndex() <= newOrderIndex) {
                    m.setOrderIndex(m.getOrderIndex() - 1);
                    moduleRepository.save(m);
                }
            }
        }

        module.setOrderIndex(newOrderIndex);

        return moduleRepository.save(module);
    }

    @Transactional
    public void reorderModules(Long courseId, List<Long> moduleIdsInOrder) {
        List<Module> modules = moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);

        Map<Long, Module> moduleMap = new HashMap<>();
        for (Module m : modules) {
            moduleMap.put(m.getId(), m);
        }

        int index = 1;
        for (Long moduleId : moduleIdsInOrder) {
            Module module = moduleMap.get(moduleId);
            if (module != null) {
                module.setOrderIndex(index++);
                moduleRepository.save(module);
            }
        }
    }

    @Transactional
    public void delete(Long id) {
        Module module = findByIdWithLessons(id);

        if (!module.getLessons().isEmpty()) {
            throw new BusinessRuleException(
                "Cannot delete module with existing lessons. " +
                "Please delete all lessons first."
            );
        }

        moduleRepository.deleteById(id);
    }

    @Transactional
    public void forceDelete(Long id) {
        if (!moduleRepository.existsById(id)) {
            throw new EntityNotFoundException("Module", id);
        }

        moduleRepository.deleteById(id);
    }

    public long count() {
        return moduleRepository.count();
    }

    public long countByCourseId(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId).size();
    }

    public int getLessonCount(Long moduleId) {
        Module module = findByIdWithLessons(moduleId);

        return module.getLessons().size();
    }

    public boolean hasQuiz(Long moduleId) {
        Module module = findByIdWithQuiz(moduleId);

        return module.getQuiz() != null;
    }
}
