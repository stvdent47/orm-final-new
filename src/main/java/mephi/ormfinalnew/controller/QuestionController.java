package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.QuestionCreateRequest;
import mephi.ormfinalnew.dto.request.QuestionUpdateRequest;
import mephi.ormfinalnew.dto.response.QuestionDetailResponse;
import mephi.ormfinalnew.dto.response.QuestionResponse;
import mephi.ormfinalnew.entity.Question;
import mephi.ormfinalnew.entity.enums.QuestionType;
import mephi.ormfinalnew.service.QuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public ResponseEntity<List<QuestionResponse>> getAllQuestions() {
        List<QuestionResponse> questions = questionService.findAll().stream()
            .map(QuestionResponse::from)
            .toList();

        return ResponseEntity.ok(questions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuestionResponse> getQuestionById(@PathVariable Long id) {
        Question question = questionService.findById(id);
        return ResponseEntity.ok(QuestionResponse.from(question));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<QuestionDetailResponse> getQuestionDetails(@PathVariable Long id) {
        Question question = questionService.findByIdWithOptions(id);
        return ResponseEntity.ok(QuestionDetailResponse.from(question));
    }

    @GetMapping("/by-quiz/{quizId}")
    public ResponseEntity<List<QuestionResponse>> getQuestionsByQuiz(@PathVariable Long quizId) {
        List<QuestionResponse> questions = questionService.findByQuizIdOrdered(quizId).stream()
            .map(QuestionResponse::from)
            .toList();

        return ResponseEntity.ok(questions);
    }

    @GetMapping("/by-quiz/{quizId}/total-points")
    public ResponseEntity<Integer> getTotalPointsByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(questionService.getTotalPointsByQuizId(quizId));
    }

    @PostMapping
    public ResponseEntity<QuestionResponse> createQuestion(@Valid @RequestBody QuestionCreateRequest request) {
        Question question;
        if (request.orderIndex() != null) {
            question = questionService.createAtPosition(
                request.quizId(),
                request.text(),
                request.type() != null ? request.type() : QuestionType.SINGLE_CHOICE,
                request.points() != null ? request.points() : 1,
                request.orderIndex()
            );
        }
        else {
            question = questionService.create(
                request.quizId(),
                request.text(),
                request.type() != null ? request.type() : QuestionType.SINGLE_CHOICE,
                request.points() != null ? request.points() : 1
            );
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(QuestionResponse.from(question));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuestionResponse> updateQuestion(
        @PathVariable Long id,
        @Valid @RequestBody QuestionUpdateRequest request
    ) {
        Question question = questionService.findById(id);

        if (request.text() != null || request.type() != null || request.points() != null) {
            question = questionService.update(
                id,
                request.text() != null ? request.text() : question.getText(),
                request.type() != null ? request.type() : question.getType(),
                request.points() != null ? request.points() : question.getPoints()
            );
        }

        if (request.orderIndex() != null) {
            question = questionService.moveToPosition(id, request.orderIndex());
        }

        return ResponseEntity.ok(QuestionResponse.from(question));
    }

    @PatchMapping("/{id}/text")
    public ResponseEntity<QuestionResponse> updateText(
        @PathVariable Long id,
        @RequestBody String text
    ) {
        Question question = questionService.updateText(id, text);
        return ResponseEntity.ok(QuestionResponse.from(question));
    }

    @PatchMapping("/{id}/type")
    public ResponseEntity<QuestionResponse> updateType(
        @PathVariable Long id,
        @RequestParam QuestionType type
    ) {
        Question question = questionService.updateType(id, type);
        return ResponseEntity.ok(QuestionResponse.from(question));
    }

    @PatchMapping("/{id}/points")
    public ResponseEntity<QuestionResponse> updatePoints(
        @PathVariable Long id,
        @RequestParam Integer points
    ) {
        Question question = questionService.updatePoints(id, points);
        return ResponseEntity.ok(QuestionResponse.from(question));
    }

    @PatchMapping("/{id}/position")
    public ResponseEntity<QuestionResponse> moveToPosition(
        @PathVariable Long id,
        @RequestParam Integer orderIndex
    ) {
        Question question = questionService.moveToPosition(id, orderIndex);
        return ResponseEntity.ok(QuestionResponse.from(question));
    }

    @PutMapping("/by-quiz/{quizId}/reorder")
    public ResponseEntity<Void> reorderQuestions(
        @PathVariable Long quizId,
        @RequestBody List<Long> questionIdsInOrder
    ) {
        questionService.reorderQuestions(quizId, questionIdsInOrder);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/force")
    public ResponseEntity<Void> forceDeleteQuestion(@PathVariable Long id) {
        questionService.forceDelete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countQuestions() {
        return ResponseEntity.ok(questionService.count());
    }

    @GetMapping("/count/by-quiz/{quizId}")
    public ResponseEntity<Long> countQuestionsByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(questionService.countByQuizId(quizId));
    }

    @GetMapping("/{id}/option-count")
    public ResponseEntity<Integer> getOptionCount(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.getOptionCount(id));
    }
}
