package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Assignment;
import mephi.ormfinalnew.entity.Student;
import mephi.ormfinalnew.entity.Submission;
import mephi.ormfinalnew.entity.enums.SubmissionStatus;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.AssignmentRepository;
import mephi.ormfinalnew.repository.StudentRepository;
import mephi.ormfinalnew.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class SubmissionService {
    private final AssignmentRepository assignmentRepository;
    private final StudentRepository studentRepository;
    private final SubmissionRepository submissionRepository;

    public SubmissionService(
        AssignmentRepository assignmentRepository,
        StudentRepository studentRepository,
        SubmissionRepository submissionRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.studentRepository = studentRepository;
        this.submissionRepository = submissionRepository;
    }

    public Submission findById(Long id) {
        return submissionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Submission", id));
    }

    public Submission findByIdWithStudentAndAssignment(Long id) {
        return submissionRepository.findByIdWithStudentAndAssignment(id)
            .orElseThrow(() -> new EntityNotFoundException("Submission", id));
    }

    public Optional<Submission> findByStudentIdAndAssignmentId(Long studentId, Long assignmentId) {
        return submissionRepository.findByStudentIdAndAssignmentId(studentId, assignmentId);
    }

    public List<Submission> findAll() {
        return submissionRepository.findAll();
    }

    public List<Submission> findByStudentId(Long studentId) {
        return submissionRepository.findByStudentId(studentId);
    }

    public List<Submission> findByStudentIdWithAssignment(Long studentId) {
        return submissionRepository.findByStudentIdWithAssignment(studentId);
    }

    public List<Submission> findByAssignmentId(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    public List<Submission> findByAssignmentIdWithStudent(Long assignmentId) {
        return submissionRepository.findByAssignmentIdWithStudent(assignmentId);
    }

    public List<Submission> findByStatus(SubmissionStatus status) {
        return submissionRepository.findByStatus(status);
    }

    public List<Submission> findPendingReview() {
        return submissionRepository.findPendingReview();
    }

    public Optional<Double> findAverageScoreByAssignmentId(Long assignmentId) {
        return submissionRepository.findAverageScoreByAssignmentId(assignmentId);
    }

    public long countGradedByStudentId(Long studentId) {
        return submissionRepository.countGradedByStudentId(studentId);
    }

    @Transactional
    public Submission submit(Long studentId, Long assignmentId, String content) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student", studentId));

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assignment", assignmentId));

        if (submissionRepository.existsByStudentIdAndAssignmentId(studentId, assignmentId)) {
            throw new DuplicateEntityException(
                "Submission", "student and assignment",
                studentId + " / " + assignmentId
            );
        }

        Submission submission = Submission.builder()
            .student(student)
            .assignment(assignment)
            .content(content)
            .submittedAt(LocalDateTime.now())
            .build();

        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission resubmit(Long studentId, Long assignmentId, String newContent) {
        Submission submission = submissionRepository.findByStudentIdAndAssignmentId(studentId, assignmentId)
            .orElseThrow(() -> new EntityNotFoundException(
                "Submission for student " + studentId + " and assignment " + assignmentId)
            );

        if (submission.getStatus() == SubmissionStatus.GRADED) {
            throw new BusinessRuleException("Cannot resubmit a graded submission");
        }

        submission.setContent(newContent);
        submission.setSubmittedAt(LocalDateTime.now());
        submission.setScore(null);
        submission.setFeedback(null);

        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission save(Submission submission) {
        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission grade(Long submissionId, Integer score, String feedback) {
        Submission submission = findByIdWithStudentAndAssignment(submissionId);
        Assignment assignment = submission.getAssignment();

        if (score != null) {
            if (score < 0) {
                throw new BusinessRuleException("Score cannot be negative");
            }
            if (assignment.getMaxScore() != null && score > assignment.getMaxScore()) {
                throw new BusinessRuleException("Score cannot exceed max score of " + assignment.getMaxScore());
            }
        }

        submission.setScore(score);
        submission.setFeedback(feedback);
        submission.setStatus(SubmissionStatus.GRADED);
        submission.setGradedAt(LocalDateTime.now());

        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission updateFeedback(Long submissionId, String newFeedback) {
        Submission submission = findById(submissionId);
        submission.setFeedback(newFeedback);

        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission updateScore(Long submissionId, Integer newScore) {
        Submission submission = findByIdWithStudentAndAssignment(submissionId);
        Assignment assignment = submission.getAssignment();

        if (newScore != null) {
            if (newScore < 0) {
                throw new BusinessRuleException("Score cannot be negative");
            }
            if (assignment.getMaxScore() != null && newScore > assignment.getMaxScore()) {
                throw new BusinessRuleException("Score cannot exceed max score of " + assignment.getMaxScore());
            }
        }

        submission.setScore(newScore);
        if (newScore != null && submission.getStatus() != SubmissionStatus.GRADED) {
            submission.setStatus(SubmissionStatus.GRADED);
        }

        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission markAsUnderReview(Long submissionId) {
        Submission submission = findById(submissionId);
        submission.setStatus(SubmissionStatus.UNDER_REVIEW);

        return submissionRepository.save(submission);
    }

    @Transactional
    public void delete(Long id) {
        if (!submissionRepository.existsById(id)) {
            throw new EntityNotFoundException("Submission", id);
        }

        submissionRepository.deleteById(id);
    }

    public long count() {
        return submissionRepository.count();
    }

    public boolean hasStudentSubmitted(Long studentId, Long assignmentId) {
        return submissionRepository.existsByStudentIdAndAssignmentId(studentId, assignmentId);
    }

    public boolean isGraded(Long submissionId) {
        Submission submission = findById(submissionId);

        return submission.getStatus() == SubmissionStatus.GRADED;
    }

    public Double getScorePercentage(Long submissionId) {
        Submission submission = findByIdWithStudentAndAssignment(submissionId);

        if (submission.getScore() == null) {
            return null;
        }

        Integer maxScore = submission.getAssignment().getMaxScore();
        if (maxScore == null || maxScore == 0) {
            return null;
        }

        return (submission.getScore().doubleValue() / maxScore) * 100;
    }

    public Map<SubmissionStatus, Long> getStatusCountsByAssignmentId(Long assignmentId) {
        List<Submission> submissions = submissionRepository.findByAssignmentId(assignmentId);
        Map<SubmissionStatus, Long> counts = new HashMap<>();

        for (SubmissionStatus status : SubmissionStatus.values()) {
            counts.put(status, 0L);
        }

        for (Submission s : submissions) {
            counts.merge(s.getStatus(), 1L, Long::sum);
        }

        return counts;
    }
}
