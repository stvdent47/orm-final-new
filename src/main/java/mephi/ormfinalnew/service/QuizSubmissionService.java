package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Quiz;
import mephi.ormfinalnew.entity.QuizSubmission;
import mephi.ormfinalnew.entity.Student;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.QuizRepository;
import mephi.ormfinalnew.repository.QuizSubmissionRepository;
import mephi.ormfinalnew.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class QuizSubmissionService {
    private final StudentRepository studentRepository;
    private final QuizRepository quizRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;

    public QuizSubmissionService(
        StudentRepository studentRepository,
        QuizRepository quizRepository,
        QuizSubmissionRepository quizSubmissionRepository
    ) {
        this.studentRepository = studentRepository;
        this.quizRepository = quizRepository;
        this.quizSubmissionRepository = quizSubmissionRepository;
    }

    public QuizSubmission findById(Long id) {
        return quizSubmissionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("QuizSubmission", id));
    }

    public QuizSubmission findByIdWithStudentAndQuiz(Long id) {
        return quizSubmissionRepository.findByIdWithStudentAndQuiz(id)
            .orElseThrow(() -> new EntityNotFoundException("QuizSubmission", id));
    }

    public List<QuizSubmission> findAll() {
        return quizSubmissionRepository.findAll();
    }

    public List<QuizSubmission> findByStudentId(Long studentId) {
        return quizSubmissionRepository.findByStudentId(studentId);
    }

    public List<QuizSubmission> findByQuizId(Long quizId) {
        return quizSubmissionRepository.findByQuizId(quizId);
    }

    public Optional<QuizSubmission> findBestByStudentIdAndQuizId(Long studentId, Long quizId) {
        return quizSubmissionRepository.findBestByStudentIdAndQuizId(studentId, quizId);
    }

    public List<QuizSubmission> findPassedByStudentId(Long studentId) {
        return quizSubmissionRepository.findByStudentIdAndPassed(studentId, true);
    }

    public Optional<Double> findAveragePercentageByQuizId(Long quizId) {
        return quizSubmissionRepository.findAveragePercentageByQuizId(quizId);
    }

    public long countByStudentId(Long studentId) {
        return quizSubmissionRepository.countByStudentId(studentId);
    }

    @Transactional
    public QuizSubmission submit(
        Long studentId,
        Long quizId,
        Map<Long, Long> answers,
        Integer timeSpentSeconds
    ) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student", studentId));

        Quiz quiz = quizRepository.findByIdWithQuestionsAndOptions(quizId)
            .orElseThrow(() -> new EntityNotFoundException("Quiz", quizId));

        int score = 0;
        int maxScore = 0;

        for (var question : quiz.getQuestions()) {
            int questionPoints = question.getPoints() != null ? question.getPoints() : 1;
            maxScore += questionPoints;

            Long selectedOptionId = answers.get(question.getId());
            if (selectedOptionId != null) {
                boolean isCorrect = question.getOptions().stream()
                    .filter(opt -> opt.getId().equals(selectedOptionId))
                    .findFirst()
                    .map(opt -> Boolean.TRUE.equals(opt.getIsCorrect()))
                    .orElse(false);

                if (isCorrect) {
                    score += questionPoints;
                }
            }
        }

        Double percentage = maxScore > 0 ? (score * 100.0) / maxScore : 0.0;
        Boolean passed = quiz.getPassingScore() != null && percentage >= quiz.getPassingScore();

        QuizSubmission submission = QuizSubmission.builder()
            .student(student)
            .quiz(quiz)
            .score(score)
            .maxScore(maxScore)
            .percentage(percentage)
            .passed(passed)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(timeSpentSeconds)
            .build();

        return quizSubmissionRepository.save(submission);
    }

    @Transactional
    public QuizSubmission save(QuizSubmission quizSubmission) {
        return quizSubmissionRepository.save(quizSubmission);
    }

    @Transactional
    public void delete(Long id) {
        if (!quizSubmissionRepository.existsById(id)) {
            throw new EntityNotFoundException("QuizSubmission", id);
        }

        quizSubmissionRepository.deleteById(id);
    }

    @Transactional
    public void deleteAllByStudentId(Long studentId) {
        List<QuizSubmission> submissions = quizSubmissionRepository.findByStudentId(studentId);
        quizSubmissionRepository.deleteAll(submissions);
    }

    @Transactional
    public void deleteAllByQuizId(Long quizId) {
        List<QuizSubmission> submissions = quizSubmissionRepository.findByQuizId(quizId);
        quizSubmissionRepository.deleteAll(submissions);
    }

    public long count() {
        return quizSubmissionRepository.count();
    }

    public boolean hasStudentPassedQuiz(Long studentId, Long quizId) {
        Optional<QuizSubmission> best = quizSubmissionRepository.findBestByStudentIdAndQuizId(studentId, quizId);

        return best.map(s -> Boolean.TRUE.equals(s.getPassed())).orElse(false);
    }

    public boolean hasStudentAttemptedQuiz(Long studentId, Long quizId) {
        List<QuizSubmission> submissions = quizSubmissionRepository.findByStudentId(studentId);

        return submissions.stream()
            .anyMatch(s -> s.getQuiz().getId().equals(quizId));
    }

    public int getAttemptCount(Long studentId, Long quizId) {
        List<QuizSubmission> submissions = quizSubmissionRepository.findByStudentId(studentId);
        return (int) submissions.stream()
            .filter(s -> s.getQuiz().getId().equals(quizId))
            .count();
    }

    public Double getBestScore(Long studentId, Long quizId) {
        return quizSubmissionRepository.findBestByStudentIdAndQuizId(studentId, quizId)
            .map(QuizSubmission::getPercentage)
            .orElse(null);
    }
}
