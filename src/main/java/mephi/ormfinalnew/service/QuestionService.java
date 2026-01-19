package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Question;
import mephi.ormfinalnew.entity.Quiz;
import mephi.ormfinalnew.entity.enums.QuestionType;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.QuestionRepository;
import mephi.ormfinalnew.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;

    public QuestionService(QuestionRepository questionRepository, QuizRepository quizRepository) {
        this.questionRepository = questionRepository;
        this.quizRepository = quizRepository;
    }

    public Question findById(Long id) {
        return questionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Question", id));
    }

    public Question findByIdWithOptions(Long id) {
        return questionRepository.findByIdWithOptions(id)
            .orElseThrow(() -> new EntityNotFoundException("Question", id));
    }

    public List<Question> findAll() {
        return questionRepository.findAll();
    }

    public List<Question> findByQuizId(Long quizId) {
        return questionRepository.findByQuizIdOrderByOrderIndexAsc(quizId);
    }

    public List<Question> findByQuizIdOrdered(Long quizId) {
        return questionRepository.findByQuizIdOrderByOrderIndexAsc(quizId);
    }

    public Integer getTotalPointsByQuizId(Long quizId) {
        return questionRepository.sumPointsByQuizId(quizId).orElse(0);
    }

    @Transactional
    public Question create(Long quizId, String text, QuestionType type, Integer points) {
        Quiz quiz = quizRepository.findById(quizId)
            .orElseThrow(() -> new EntityNotFoundException("Quiz", quizId));

        List<Question> existingQuestions = questionRepository.findByQuizIdOrderByOrderIndexAsc(quizId);
        int newOrderIndex = existingQuestions.isEmpty() ? 1 : existingQuestions.size() + 1;

        Question question = Question.builder()
            .quiz(quiz)
            .text(text)
            .type(type != null ? type : QuestionType.SINGLE_CHOICE)
            .points(points != null ? points : 1)
            .orderIndex(newOrderIndex)
            .build();

        return questionRepository.save(question);
    }

    @Transactional
    public Question createAtPosition(Long quizId, String text, QuestionType type, Integer points, Integer orderIndex) {
        Quiz quiz = quizRepository.findById(quizId)
            .orElseThrow(() -> new EntityNotFoundException("Quiz", quizId));

        List<Question> existingQuestions = questionRepository.findByQuizIdOrderByOrderIndexAsc(quizId);
        for (Question q : existingQuestions) {
            if (q.getOrderIndex() >= orderIndex) {
                q.setOrderIndex(q.getOrderIndex() + 1);
                questionRepository.save(q);
            }
        }

        Question question = Question.builder()
            .quiz(quiz)
            .text(text)
            .type(type != null ? type : QuestionType.SINGLE_CHOICE)
            .points(points != null ? points : 1)
            .orderIndex(orderIndex)
            .build();

        return questionRepository.save(question);
    }

    @Transactional
    public Question save(Question question) {
        return questionRepository.save(question);
    }

    @Transactional
    public Question updateText(Long questionId, String newText) {
        Question question = findById(questionId);
        question.setText(newText);

        return questionRepository.save(question);
    }

    @Transactional
    public Question updateType(Long questionId, QuestionType newType) {
        Question question = findById(questionId);
        question.setType(newType);

        return questionRepository.save(question);
    }

    @Transactional
    public Question updatePoints(Long questionId, Integer newPoints) {
        Question question = findById(questionId);

        if (newPoints != null && newPoints < 0) {
            throw new BusinessRuleException("Points cannot be negative");
        }

        question.setPoints(newPoints);

        return questionRepository.save(question);
    }

    @Transactional
    public Question update(Long questionId, String text, QuestionType type, Integer points) {
        Question question = findById(questionId);

        if (text != null) {
            question.setText(text);
        }

        if (type != null) {
            question.setType(type);
        }

        if (points != null) {
            if (points < 0) {
                throw new BusinessRuleException("Points cannot be negative");
            }

            question.setPoints(points);
        }

        return questionRepository.save(question);
    }

    @Transactional
    public Question moveToPosition(Long questionId, Integer newOrderIndex) {
        Question question = findById(questionId);
        Long quizId = question.getQuiz().getId();
        Integer currentIndex = question.getOrderIndex();

        if (currentIndex.equals(newOrderIndex)) {
            return question;
        }

        List<Question> questions = questionRepository.findByQuizIdOrderByOrderIndexAsc(quizId);

        if (newOrderIndex < currentIndex) {
            for (Question q : questions) {
                if (q.getOrderIndex() >= newOrderIndex && q.getOrderIndex() < currentIndex) {
                    q.setOrderIndex(q.getOrderIndex() + 1);
                    questionRepository.save(q);
                }
            }
        }
        else {
            for (Question q : questions) {
                if (q.getOrderIndex() > currentIndex && q.getOrderIndex() <= newOrderIndex) {
                    q.setOrderIndex(q.getOrderIndex() - 1);
                    questionRepository.save(q);
                }
            }
        }

        question.setOrderIndex(newOrderIndex);

        return questionRepository.save(question);
    }

    @Transactional
    public void reorderQuestions(Long quizId, List<Long> questionIdsInOrder) {
        List<Question> questions = questionRepository.findByQuizIdOrderByOrderIndexAsc(quizId);

        Map<Long, Question> questionMap = new HashMap<>();
        for (Question q : questions) {
            questionMap.put(q.getId(), q);
        }

        int index = 1;
        for (Long questionId : questionIdsInOrder) {
            Question question = questionMap.get(questionId);
            if (question != null) {
                question.setOrderIndex(index++);
                questionRepository.save(question);
            }
        }
    }

    @Transactional
    public void delete(Long id) {
        Question question = findByIdWithOptions(id);

        if (!question.getOptions().isEmpty()) {
            throw new BusinessRuleException("Cannot delete question with existing answer options. " +
                    "Please delete all options first.");
        }

        questionRepository.deleteById(id);
    }

    @Transactional
    public void forceDelete(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new EntityNotFoundException("Question", id);
        }

        questionRepository.deleteById(id);
    }

    public long count() {
        return questionRepository.count();
    }

    public long countByQuizId(Long quizId) {
        return questionRepository.findByQuizIdOrderByOrderIndexAsc(quizId).size();
    }

    public int getOptionCount(Long questionId) {
        Question question = findByIdWithOptions(questionId);

        return question.getOptions().size();
    }
}
