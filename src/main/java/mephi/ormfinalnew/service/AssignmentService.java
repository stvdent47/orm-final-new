package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Assignment;
import mephi.ormfinalnew.entity.Lesson;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.AssignmentRepository;
import mephi.ormfinalnew.repository.LessonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AssignmentService {
    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;

    public AssignmentService(AssignmentRepository assignmentRepository, LessonRepository lessonRepository) {
        this.assignmentRepository = assignmentRepository;
        this.lessonRepository = lessonRepository;
    }

    public Assignment findById(Long id) {
        return assignmentRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Assignment", id));
    }

    public Assignment findByIdWithSubmissions(Long id) {
        return assignmentRepository.findByIdWithSubmissions(id)
            .orElseThrow(() -> new EntityNotFoundException("Assignment", id));
    }

    public List<Assignment> findAll() {
        return assignmentRepository.findAll();
    }

    public List<Assignment> findByLessonId(Long lessonId) {
        return assignmentRepository.findByLessonId(lessonId);
    }

    public List<Assignment> findByCourseId(Long courseId) {
        return assignmentRepository.findByCourseId(courseId);
    }

    public List<Assignment> findOverdueByStudentId(Long studentId) {
        return assignmentRepository.findOverdueByStudentId(studentId, LocalDateTime.now());
    }

    public List<Assignment> findUpcoming(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = now.plusDays(days);

        return assignmentRepository.findAll().stream()
            .filter(a -> a.getDueDate() != null)
            .filter(a -> a.getDueDate().isAfter(now) && a.getDueDate().isBefore(deadline))
            .sorted(Comparator.comparing(Assignment::getDueDate))
            .toList();
    }

    @Transactional
    public Assignment create(Long lessonId, String title, String description, LocalDateTime dueDate, Integer maxScore) {
        Lesson lesson = lessonRepository.findById(lessonId)
            .orElseThrow(() -> new EntityNotFoundException("Lesson", lessonId));

        if (dueDate != null && dueDate.isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Due date cannot be in the past");
        }

        Assignment assignment = Assignment.builder()
            .lesson(lesson)
            .title(title)
            .description(description)
            .dueDate(dueDate)
            .maxScore(maxScore != null ? maxScore : 100)
            .build();

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment save(Assignment assignment) {
        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment updateTitle(Long assignmentId, String newTitle) {
        Assignment assignment = findById(assignmentId);
        assignment.setTitle(newTitle);

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment updateDescription(Long assignmentId, String newDescription) {
        Assignment assignment = findById(assignmentId);
        assignment.setDescription(newDescription);

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment updateDueDate(Long assignmentId, LocalDateTime newDueDate) {
        Assignment assignment = findById(assignmentId);
        assignment.setDueDate(newDueDate);

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment extendDueDate(Long assignmentId, int additionalDays) {
        Assignment assignment = findById(assignmentId);

        if (assignment.getDueDate() == null) {
            throw new BusinessRuleException("Cannot extend due date: assignment has no due date set");
        }

        LocalDateTime newDueDate = assignment.getDueDate().plusDays(additionalDays);
        assignment.setDueDate(newDueDate);

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment updateMaxScore(Long assignmentId, Integer newMaxScore) {
        Assignment assignment = findById(assignmentId);

        if (newMaxScore != null && newMaxScore <= 0) {
            throw new BusinessRuleException("Max score must be a positive number");
        }

        assignment.setMaxScore(newMaxScore);

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment update(
        Long assignmentId,
        String title,
        String description,
        LocalDateTime dueDate,
        Integer maxScore
    ) {
        Assignment assignment = findById(assignmentId);

        if (title != null) {
            assignment.setTitle(title);
        }

        if (description != null) {
            assignment.setDescription(description);
        }

        if (dueDate != null) {
            assignment.setDueDate(dueDate);
        }

        if (maxScore != null) {
            if (maxScore <= 0) {
                throw new BusinessRuleException("Max score must be a positive number");
            }

            assignment.setMaxScore(maxScore);
        }

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public void delete(Long id) {
        Assignment assignment = findByIdWithSubmissions(id);

        if (!assignment.getSubmissions().isEmpty()) {
            throw new BusinessRuleException(
                "Cannot delete assignment with existing submissions. " +
                "Please delete all submissions first."
            );
        }

        assignmentRepository.deleteById(id);
    }

    @Transactional
    public void forceDelete(Long id) {
        if (!assignmentRepository.existsById(id)) {
            throw new EntityNotFoundException("Assignment", id);
        }

        assignmentRepository.deleteById(id);
    }

    public long count() {
        return assignmentRepository.count();
    }

    public int getSubmissionCount(Long assignmentId) {
        Assignment assignment = findByIdWithSubmissions(assignmentId);

        return assignment.getSubmissions().size();
    }

    public boolean isOverdue(Long assignmentId) {
        Assignment assignment = findById(assignmentId);
        return assignment.getDueDate() != null && assignment.getDueDate().isBefore(LocalDateTime.now());

    }

    public boolean isDueSoon(Long assignmentId, int hoursThreshold) {
        Assignment assignment = findById(assignmentId);

        if (assignment.getDueDate() == null) {
            return false;
        }

        LocalDateTime threshold = LocalDateTime.now().plusHours(hoursThreshold);

        return assignment.getDueDate().isAfter(LocalDateTime.now()) &&
            assignment.getDueDate().isBefore(threshold);
    }
}
