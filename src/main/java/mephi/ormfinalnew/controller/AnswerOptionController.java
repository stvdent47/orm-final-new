package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.AnswerOptionCreateRequest;
import mephi.ormfinalnew.dto.request.AnswerOptionUpdateRequest;
import mephi.ormfinalnew.dto.response.AnswerOptionResponse;
import mephi.ormfinalnew.entity.AnswerOption;
import mephi.ormfinalnew.service.AnswerOptionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/answer-options")
public class AnswerOptionController {
    private final AnswerOptionService answerOptionService;

    public AnswerOptionController(AnswerOptionService answerOptionService) {
        this.answerOptionService = answerOptionService;
    }

    @GetMapping
    public ResponseEntity<List<AnswerOptionResponse>> getAllAnswerOptions() {
        List<AnswerOptionResponse> options = answerOptionService.findAll().stream()
            .map(AnswerOptionResponse::from)
            .toList();

        return ResponseEntity.ok(options);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnswerOptionResponse> getAnswerOptionById(@PathVariable Long id) {
        AnswerOption option = answerOptionService.findById(id);
        return ResponseEntity.ok(AnswerOptionResponse.from(option));
    }

    @GetMapping("/by-question/{questionId}")
    public ResponseEntity<List<AnswerOptionResponse>> getAnswerOptionsByQuestion(@PathVariable Long questionId) {
        List<AnswerOptionResponse> options = answerOptionService.findByQuestionId(questionId).stream()
            .map(AnswerOptionResponse::from)
            .toList();

        return ResponseEntity.ok(options);
    }

    @GetMapping("/by-question/{questionId}/correct")
    public ResponseEntity<List<AnswerOptionResponse>> getCorrectAnswersByQuestion(@PathVariable Long questionId) {
        List<AnswerOptionResponse> options = answerOptionService.findCorrectByQuestionId(questionId).stream()
            .map(AnswerOptionResponse::from)
            .toList();

        return ResponseEntity.ok(options);
    }

    @GetMapping("/by-question/{questionId}/correct-count")
    public ResponseEntity<Long> countCorrectByQuestion(@PathVariable Long questionId) {
        return ResponseEntity.ok(answerOptionService.countCorrectByQuestionId(questionId));
    }

    @PostMapping
    public ResponseEntity<AnswerOptionResponse> createAnswerOption(@Valid @RequestBody AnswerOptionCreateRequest request) {
        AnswerOption option = answerOptionService.create(
            request.questionId(),
            request.text(),
            request.isCorrect() != null ? request.isCorrect() : false
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(AnswerOptionResponse.from(option));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnswerOptionResponse> updateAnswerOption(
        @PathVariable Long id,
        @Valid @RequestBody AnswerOptionUpdateRequest request
    ) {
        AnswerOption option = answerOptionService.update(
            id,
            request.text(),
            request.isCorrect()
        );
        return ResponseEntity.ok(AnswerOptionResponse.from(option));
    }

    @PatchMapping("/{id}/text")
    public ResponseEntity<AnswerOptionResponse> updateText(
        @PathVariable Long id,
        @RequestBody String text
    ) {
        AnswerOption option = answerOptionService.updateText(id, text);
        return ResponseEntity.ok(AnswerOptionResponse.from(option));
    }

    @PatchMapping("/{id}/correct")
    public ResponseEntity<AnswerOptionResponse> setCorrect(
        @PathVariable Long id,
        @RequestParam Boolean isCorrect
    ) {
        AnswerOption option = answerOptionService.setCorrect(id, isCorrect);
        return ResponseEntity.ok(AnswerOptionResponse.from(option));
    }

    @PatchMapping("/{id}/mark-correct")
    public ResponseEntity<AnswerOptionResponse> markAsCorrect(@PathVariable Long id) {
        AnswerOption option = answerOptionService.markAsCorrect(id);
        return ResponseEntity.ok(AnswerOptionResponse.from(option));
    }

    @PatchMapping("/{id}/mark-incorrect")
    public ResponseEntity<AnswerOptionResponse> markAsIncorrect(@PathVariable Long id) {
        AnswerOption option = answerOptionService.markAsIncorrect(id);
        return ResponseEntity.ok(AnswerOptionResponse.from(option));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnswerOption(@PathVariable Long id) {
        answerOptionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-question/{questionId}")
    public ResponseEntity<Void> deleteAllByQuestion(@PathVariable Long questionId) {
        answerOptionService.deleteAllByQuestionId(questionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countAnswerOptions() {
        return ResponseEntity.ok(answerOptionService.count());
    }

    @GetMapping("/by-question/{questionId}/has-correct")
    public ResponseEntity<Boolean> hasCorrectAnswer(@PathVariable Long questionId) {
        return ResponseEntity.ok(answerOptionService.hasCorrectAnswer(questionId));
    }
}
