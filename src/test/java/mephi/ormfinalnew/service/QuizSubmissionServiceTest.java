package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.*;
import mephi.ormfinalnew.entity.enums.QuestionType;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.QuizRepository;
import mephi.ormfinalnew.repository.QuizSubmissionRepository;
import mephi.ormfinalnew.repository.StudentRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class QuizSubmissionServiceTest {
    @Mock
    private QuizSubmissionRepository quizSubmissionRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private QuizRepository quizRepository;

    @InjectMocks
    private QuizSubmissionService quizSubmissionService;

    private Student student;
    private Quiz quiz;
    private QuizSubmission quizSubmission;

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

        quiz = Quiz.builder()
            .title("Test Quiz")
            .description("Quiz description")
            .timeLimitMinutes(15)
            .passingScore(70)
            .build();
        quiz.setId(1L);

        AnswerOption correctOption1 = AnswerOption.builder()
            .text("Correct answer")
            .isCorrect(true)
            .build();
        correctOption1.setId(1L);

        AnswerOption wrongOption1 = AnswerOption.builder()
            .text("Wrong answer")
            .isCorrect(false)
            .build();
        wrongOption1.setId(2L);

        AnswerOption correctOption2 = AnswerOption.builder()
            .text("Another correct")
            .isCorrect(true)
            .build();
        correctOption2.setId(3L);

        Question question1 = Question.builder()
            .text("Question 1?")
            .type(QuestionType.SINGLE_CHOICE)
            .orderIndex(1)
            .points(1)
            .quiz(quiz)
            .options(List.of(correctOption1, wrongOption1))
            .build();
        question1.setId(1L);

        Question question2 = Question.builder()
            .text("Question 2?")
            .type(QuestionType.SINGLE_CHOICE)
            .orderIndex(2)
            .points(1)
            .quiz(quiz)
            .options(List.of(correctOption2))
            .build();
        question2.setId(2L);

        quiz.setQuestions(List.of(question1, question2));

        quizSubmission = QuizSubmission.builder()
            .student(student)
            .quiz(quiz)
            .score(2)
            .maxScore(2)
            .percentage(100.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(300)
            .build();
        quizSubmission.setId(1L);
    }

    @Test
    @Order(1)
    @DisplayName("Should find quiz submission by ID")
    void shouldFindById() {
        when(quizSubmissionRepository.findById(1L)).thenReturn(Optional.of(quizSubmission));

        QuizSubmission found = quizSubmissionService.findById(1L);

        assertThat(found).isNotNull();
        assertThat(found.getScore()).isEqualTo(2);
        assertThat(found.getPassed()).isTrue();
    }

    @Test
    @Order(2)
    @DisplayName("Should throw when quiz submission not found")
    void shouldThrowWhenNotFound() {
        when(quizSubmissionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quizSubmissionService.findById(999L))
            .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Order(3)
    @DisplayName("Should submit quiz with correct answers")
    void shouldSubmitQuizWithCorrectAnswers() {
        Map<Long, Long> answers = new HashMap<>();
        answers.put(1L, 1L); // correct
        answers.put(2L, 3L); // correct

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(quizRepository.findByIdWithQuestionsAndOptions(1L)).thenReturn(Optional.of(quiz));
        when(quizSubmissionRepository.save(any(QuizSubmission.class))).thenAnswer(invocation -> {
            QuizSubmission qs = invocation.getArgument(0);
            qs.setId(1L);
            return qs;
        });

        QuizSubmission result = quizSubmissionService.submit(1L, 1L, answers, 300);

        assertThat(result).isNotNull();
        assertThat(result.getScore()).isEqualTo(2);
        assertThat(result.getMaxScore()).isEqualTo(2);
        assertThat(result.getPercentage()).isEqualTo(100.0);
        assertThat(result.getPassed()).isTrue();
    }

    @Test
    @Order(4)
    @DisplayName("Should submit quiz with wrong answers and fail")
    void shouldSubmitQuizWithWrongAnswers() {
        Map<Long, Long> answers = new HashMap<>();
        answers.put(1L, 2L); // wrong
        answers.put(2L, 3L); // correct

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(quizRepository.findByIdWithQuestionsAndOptions(1L)).thenReturn(Optional.of(quiz));
        when(quizSubmissionRepository.save(any(QuizSubmission.class))).thenAnswer(invocation -> {
            QuizSubmission qs = invocation.getArgument(0);
            qs.setId(1L);
            return qs;
        });

        QuizSubmission result = quizSubmissionService.submit(1L, 1L, answers, 400);

        assertThat(result).isNotNull();
        assertThat(result.getScore()).isEqualTo(1);
        assertThat(result.getPercentage()).isEqualTo(50.0);
        assertThat(result.getPassed()).isFalse();
    }

    @Test
    @Order(5)
    @DisplayName("Should find submissions by student ID")
    void shouldFindByStudentId() {
        when(quizSubmissionRepository.findByStudentId(1L)).thenReturn(List.of(quizSubmission));

        List<QuizSubmission> submissions = quizSubmissionService.findByStudentId(1L);

        assertThat(submissions).hasSize(1);
    }

    @Test
    @Order(6)
    @DisplayName("Should find submissions by quiz ID")
    void shouldFindByQuizId() {
        when(quizSubmissionRepository.findByQuizId(1L)).thenReturn(List.of(quizSubmission));

        List<QuizSubmission> submissions = quizSubmissionService.findByQuizId(1L);

        assertThat(submissions).hasSize(1);
    }

    @Test
    @Order(7)
    @DisplayName("Should find passed submissions by student")
    void shouldFindPassedByStudent() {
        when(quizSubmissionRepository.findByStudentIdAndPassed(1L, true))
            .thenReturn(List.of(quizSubmission));

        List<QuizSubmission> passed = quizSubmissionService.findPassedByStudentId(1L);

        assertThat(passed).hasSize(1);
        assertThat(passed.getFirst().getPassed()).isTrue();
    }

    @Test
    @Order(8)
    @DisplayName("Should find average percentage by quiz")
    void shouldFindAveragePercentage() {
        when(quizSubmissionRepository.findAveragePercentageByQuizId(1L))
            .thenReturn(Optional.of(75.5));

        Optional<Double> average = quizSubmissionService.findAveragePercentageByQuizId(1L);

        assertThat(average).isPresent();
        assertThat(average.get()).isEqualTo(75.5);
    }

    @Test
    @Order(9)
    @DisplayName("Should count submissions by student")
    void shouldCountByStudent() {
        when(quizSubmissionRepository.countByStudentId(1L)).thenReturn(3L);

        long count = quizSubmissionService.countByStudentId(1L);

        assertThat(count).isEqualTo(3L);
    }

    @Test
    @Order(10)
    @DisplayName("Should delete quiz submission")
    void shouldDeleteQuizSubmission() {
        when(quizSubmissionRepository.existsById(1L)).thenReturn(true);
        doNothing().when(quizSubmissionRepository).deleteById(1L);

        quizSubmissionService.delete(1L);

        verify(quizSubmissionRepository).deleteById(1L);
    }
}
