package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Assignment;
import mephi.ormfinalnew.entity.Student;
import mephi.ormfinalnew.entity.Submission;
import mephi.ormfinalnew.entity.enums.SubmissionStatus;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.AssignmentRepository;
import mephi.ormfinalnew.repository.StudentRepository;
import mephi.ormfinalnew.repository.SubmissionRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SubmissionServiceTest {
    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @InjectMocks
    private SubmissionService submissionService;

    private Student student;
    private Assignment assignment;
    private Submission submission;

    @BeforeEach
    void setUp() {
        student = Student.builder()
            .name("Test Student")
            .email("student@test.com")
            .password("password123")
            .role(UserRole.STUDENT)
            .studentNumber("STU-001")
            .enrollmentDate(LocalDate.of(2023, 9, 1))
            .build();
        student.setId(1L);

        assignment = Assignment.builder()
            .title("Test Assignment")
            .description("Complete the task")
            .dueDate(LocalDateTime.now().plusDays(7))
            .maxScore(100)
            .build();
        assignment.setId(1L);

        submission = Submission.builder()
            .student(student)
            .assignment(assignment)
            .content("My solution")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();
        submission.setId(1L);
    }

    @Test
    @Order(1)
    @DisplayName("Should find submission by ID")
    void shouldFindById() {
        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));

        Submission found = submissionService.findById(1L);

        assertThat(found).isNotNull();
        assertThat(found.getContent()).isEqualTo("My solution");
    }

    @Test
    @Order(2)
    @DisplayName("Should throw when submission not found")
    void shouldThrowWhenNotFound() {
        when(submissionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> submissionService.findById(999L))
            .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Order(3)
    @DisplayName("Should submit assignment")
    void shouldSubmitAssignment() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(submissionRepository.existsByStudentIdAndAssignmentId(1L, 1L)).thenReturn(false);
        when(submissionRepository.save(any(Submission.class))).thenAnswer(invocation -> {
            Submission s = invocation.getArgument(0);
            s.setId(1L);
            return s;
        });

        Submission created = submissionService.submit(1L, 1L, "My solution code");

        assertThat(created).isNotNull();
        assertThat(created.getContent()).isEqualTo("My solution code");
        assertThat(created.getStatus()).isEqualTo(SubmissionStatus.SUBMITTED);
        assertThat(created.getSubmittedAt()).isNotNull();
    }

    @Test
    @Order(4)
    @DisplayName("Should throw when submission already exists")
    void shouldThrowWhenAlreadySubmitted() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(submissionRepository.existsByStudentIdAndAssignmentId(1L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> submissionService.submit(1L, 1L, "Solution"))
            .isInstanceOf(DuplicateEntityException.class);
    }

    @Test
    @Order(5)
    @DisplayName("Should find submissions by student ID")
    void shouldFindByStudentId() {
        when(submissionRepository.findByStudentId(1L)).thenReturn(List.of(submission));

        List<Submission> submissions = submissionService.findByStudentId(1L);

        assertThat(submissions).hasSize(1);
    }

    @Test
    @Order(6)
    @DisplayName("Should find submissions by assignment ID")
    void shouldFindByAssignmentId() {
        when(submissionRepository.findByAssignmentId(1L)).thenReturn(List.of(submission));

        List<Submission> submissions = submissionService.findByAssignmentId(1L);

        assertThat(submissions).hasSize(1);
    }

    @Test
    @Order(7)
    @DisplayName("Should grade submission")
    void shouldGradeSubmission() {
        when(submissionRepository.findByIdWithStudentAndAssignment(1L)).thenReturn(Optional.of(submission));
        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);

        Submission graded = submissionService.grade(1L, 95, "Excellent work!");

        assertThat(graded.getScore()).isEqualTo(95);
        assertThat(graded.getFeedback()).isEqualTo("Excellent work!");
        assertThat(graded.getStatus()).isEqualTo(SubmissionStatus.GRADED);
        assertThat(graded.getGradedAt()).isNotNull();
    }

    @Test
    @Order(8)
    @DisplayName("Should find pending review submissions")
    void shouldFindPendingReview() {
        when(submissionRepository.findPendingReview()).thenReturn(List.of(submission));

        List<Submission> pending = submissionService.findPendingReview();

        assertThat(pending).hasSize(1);
        assertThat(pending.getFirst().getStatus()).isEqualTo(SubmissionStatus.SUBMITTED);
    }

    @Test
    @Order(9)
    @DisplayName("Should find average score by assignment")
    void shouldFindAverageScore() {
        when(submissionRepository.findAverageScoreByAssignmentId(1L))
            .thenReturn(Optional.of(85.5));

        Optional<Double> average = submissionService.findAverageScoreByAssignmentId(1L);

        assertThat(average).isPresent();
        assertThat(average.get()).isEqualTo(85.5);
    }

    @Test
    @Order(10)
    @DisplayName("Should mark submission as under review")
    void shouldMarkAsUnderReview() {
        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));
        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);

        Submission underReview = submissionService.markAsUnderReview(1L);

        assertThat(underReview.getStatus()).isEqualTo(SubmissionStatus.UNDER_REVIEW);
    }
}
