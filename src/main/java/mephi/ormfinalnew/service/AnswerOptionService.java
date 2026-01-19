package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.AnswerOption;
import mephi.ormfinalnew.entity.Question;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.AnswerOptionRepository;
import mephi.ormfinalnew.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AnswerOptionService {
    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;

    public AnswerOptionService(
        AnswerOptionRepository answerOptionRepository,
        QuestionRepository questionRepository
    ) {
        this.answerOptionRepository = answerOptionRepository;
        this.questionRepository = questionRepository;
    }

    public AnswerOption findById(Long id) {
        return answerOptionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("AnswerOption", id));
    }

    public List<AnswerOption> findAll() {
        return answerOptionRepository.findAll();
    }

    public List<AnswerOption> findByQuestionId(Long questionId) {
        return answerOptionRepository.findByQuestionId(questionId);
    }

    public List<AnswerOption> findCorrectByQuestionId(Long questionId) {
        return answerOptionRepository.findCorrectByQuestionId(questionId);
    }

    public long countCorrectByQuestionId(Long questionId) {
        return answerOptionRepository.countCorrectByQuestionId(questionId);
    }

    @Transactional
    public AnswerOption create(Long questionId, String text, Boolean isCorrect) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new EntityNotFoundException("Question", questionId));

        AnswerOption option = AnswerOption.builder()
            .question(question)
            .text(text)
            .isCorrect(isCorrect != null ? isCorrect : false)
            .build();

        return answerOptionRepository.save(option);
    }

    @Transactional
    public AnswerOption save(AnswerOption answerOption) {
        return answerOptionRepository.save(answerOption);
    }

    @Transactional
    public AnswerOption updateText(Long optionId, String newText) {
        AnswerOption option = findById(optionId);
        option.setText(newText);

        return answerOptionRepository.save(option);
    }

    @Transactional
    public AnswerOption setCorrect(Long optionId, Boolean isCorrect) {
        AnswerOption option = findById(optionId);
        option.setIsCorrect(isCorrect);

        return answerOptionRepository.save(option);
    }

    @Transactional
    public AnswerOption markAsCorrect(Long optionId) {
        return setCorrect(optionId, true);
    }

    @Transactional
    public AnswerOption markAsIncorrect(Long optionId) {
        return setCorrect(optionId, false);
    }

    @Transactional
    public AnswerOption update(Long optionId, String text, Boolean isCorrect) {
        AnswerOption option = findById(optionId);

        if (text != null) {
            option.setText(text);
        }
        if (isCorrect != null) {
            option.setIsCorrect(isCorrect);
        }

        return answerOptionRepository.save(option);
    }

    @Transactional
    public void delete(Long id) {
        if (!answerOptionRepository.existsById(id)) {
            throw new EntityNotFoundException("AnswerOption", id);
        }

        answerOptionRepository.deleteById(id);
    }

    @Transactional
    public void deleteAllByQuestionId(Long questionId) {
        List<AnswerOption> options = answerOptionRepository.findByQuestionId(questionId);
        answerOptionRepository.deleteAll(options);
    }

    public long count() {
        return answerOptionRepository.count();
    }

    public boolean hasCorrectAnswer(Long questionId) {
        return answerOptionRepository.countCorrectByQuestionId(questionId) > 0;
    }

    public void validateQuestionHasCorrectAnswer(Long questionId) {
        if (!hasCorrectAnswer(questionId)) {
            throw new BusinessRuleException("Question must have at least one correct answer");
        }
    }
}
