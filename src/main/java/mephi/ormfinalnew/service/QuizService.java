package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Module;
import mephi.ormfinalnew.entity.Quiz;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.ModuleRepository;
import mephi.ormfinalnew.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class QuizService {
    private final ModuleRepository moduleRepository;
    private final QuizRepository quizRepository;

    public QuizService(QuizRepository quizRepository, ModuleRepository moduleRepository) {
        this.quizRepository = quizRepository;
        this.moduleRepository = moduleRepository;
    }

    public Quiz findById(Long id) {
        return quizRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Quiz", id));
    }

    public Quiz findByIdWithQuestionsAndOptions(Long id) {
        return quizRepository.findByIdWithQuestionsAndOptions(id)
            .orElseThrow(() -> new EntityNotFoundException("Quiz", id));
    }

    public Optional<Quiz> findByModuleId(Long moduleId) {
        return quizRepository.findByModuleId(moduleId);
    }

    public List<Quiz> findAll() {
        return quizRepository.findAll();
    }

    public List<Quiz> findByCourseId(Long courseId) {
        return quizRepository.findByCourseId(courseId);
    }

    @Transactional
    public Quiz create(Long moduleId, String title, String description, Integer passingScore, Integer timeLimitMinutes) {
        Module module = moduleRepository.findById(moduleId)
            .orElseThrow(() -> new EntityNotFoundException("Module", moduleId));

        if (quizRepository.findByModuleId(moduleId).isPresent()) {
            throw new BusinessRuleException("Module already has a quiz assigned");
        }

        Quiz quiz = Quiz.builder()
            .module(module)
            .title(title)
            .description(description)
            .passingScore(passingScore != null ? passingScore : 60)
            .timeLimitMinutes(timeLimitMinutes)
            .build();

        return quizRepository.save(quiz);
    }

    @Transactional
    public Quiz save(Quiz quiz) {
        return quizRepository.save(quiz);
    }

    @Transactional
    public Quiz updateTitle(Long quizId, String newTitle) {
        Quiz quiz = findById(quizId);
        quiz.setTitle(newTitle);

        return quizRepository.save(quiz);
    }

    @Transactional
    public Quiz updateDescription(Long quizId, String newDescription) {
        Quiz quiz = findById(quizId);
        quiz.setDescription(newDescription);

        return quizRepository.save(quiz);
    }

    @Transactional
    public Quiz updatePassingScore(Long quizId, Integer newPassingScore) {
        Quiz quiz = findById(quizId);

        if (newPassingScore != null && (newPassingScore < 0 || newPassingScore > 100)) {
            throw new BusinessRuleException("Passing score must be between 0 and 100");
        }

        quiz.setPassingScore(newPassingScore);

        return quizRepository.save(quiz);
    }

    @Transactional
    public Quiz updateTimeLimit(Long quizId, Integer newTimeLimitMinutes) {
        Quiz quiz = findById(quizId);

        if (newTimeLimitMinutes != null && newTimeLimitMinutes <= 0) {
            throw new BusinessRuleException("Time limit must be a positive number");
        }

        quiz.setTimeLimitMinutes(newTimeLimitMinutes);

        return quizRepository.save(quiz);
    }

    @Transactional
    public Quiz update(Long quizId, String title, String description, Integer passingScore, Integer timeLimitMinutes) {
        Quiz quiz = findById(quizId);

        if (title != null) {
            quiz.setTitle(title);
        }

        if (description != null) {
            quiz.setDescription(description);
        }

        if (passingScore != null) {
            if (passingScore < 0 || passingScore > 100) {
                throw new BusinessRuleException("Passing score must be between 0 and 100");
            }

            quiz.setPassingScore(passingScore);
        }

        if (timeLimitMinutes != null) {
            if (timeLimitMinutes <= 0) {
                throw new BusinessRuleException("Time limit must be a positive number");
            }

            quiz.setTimeLimitMinutes(timeLimitMinutes);
        }

        return quizRepository.save(quiz);
    }

    @Transactional
    public void delete(Long id) {
        Quiz quiz = findByIdWithQuestionsAndOptions(id);

        if (!quiz.getQuestions().isEmpty()) {
            throw new BusinessRuleException("Cannot delete quiz with existing questions. Please delete all questions first.");
        }

        quizRepository.deleteById(id);
    }

    @Transactional
    public void forceDelete(Long id) {
        if (!quizRepository.existsById(id)) {
            throw new EntityNotFoundException("Quiz", id);
        }

        quizRepository.deleteById(id);
    }

    public long count() {
        return quizRepository.count();
    }

    public int getQuestionCount(Long quizId) {
        Quiz quiz = findByIdWithQuestionsAndOptions(quizId);

        return quiz.getQuestions().size();
    }

    public boolean hasTimeLimit(Long quizId) {
        Quiz quiz = findById(quizId);

        return quiz.getTimeLimitMinutes() != null && quiz.getTimeLimitMinutes() > 0;
    }
}
