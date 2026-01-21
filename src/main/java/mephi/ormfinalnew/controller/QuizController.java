package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.QuizCreateRequest;
import mephi.ormfinalnew.dto.request.QuizUpdateRequest;
import mephi.ormfinalnew.dto.response.QuizDetailResponse;
import mephi.ormfinalnew.dto.response.QuizResponse;
import mephi.ormfinalnew.entity.Quiz;
import mephi.ormfinalnew.service.QuizService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping
    public ResponseEntity<List<QuizResponse>> getAllQuizzes() {
        List<QuizResponse> quizzes = quizService.findAll().stream()
            .map(QuizResponse::from)
            .toList();

        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizResponse> getQuizById(@PathVariable Long id) {
        Quiz quiz = quizService.findById(id);
        return ResponseEntity.ok(QuizResponse.from(quiz));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<QuizDetailResponse> getQuizDetails(@PathVariable Long id) {
        Quiz quiz = quizService.findByIdWithQuestionsAndOptions(id);
        return ResponseEntity.ok(QuizDetailResponse.from(quiz));
    }

    @GetMapping("/by-module/{moduleId}")
    public ResponseEntity<QuizResponse> getQuizByModule(@PathVariable Long moduleId) {
        Optional<Quiz> quiz = quizService.findByModuleId(moduleId);
        return quiz
            .map(q -> ResponseEntity.ok(QuizResponse.from(q)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<QuizResponse>> getQuizzesByCourse(@PathVariable Long courseId) {
        List<QuizResponse> quizzes = quizService.findByCourseId(courseId).stream()
            .map(QuizResponse::from)
            .toList();

        return ResponseEntity.ok(quizzes);
    }

    @PostMapping
    public ResponseEntity<QuizResponse> createQuiz(@Valid @RequestBody QuizCreateRequest request) {
        Quiz quiz = quizService.create(
            request.moduleId(),
            request.title(),
            request.description(),
            request.passingScore() != null ? request.passingScore() : 60,
            request.timeLimitMinutes()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(QuizResponse.from(quiz));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuizResponse> updateQuiz(
        @PathVariable Long id,
        @Valid @RequestBody QuizUpdateRequest request
    ) {
        Quiz quiz = quizService.update(
            id,
            request.title(),
            request.description(),
            request.passingScore(),
            request.timeLimitMinutes()
        );
        return ResponseEntity.ok(QuizResponse.from(quiz));
    }

    @PatchMapping("/{id}/title")
    public ResponseEntity<QuizResponse> updateTitle(
        @PathVariable Long id,
        @RequestParam String title
    ) {
        Quiz quiz = quizService.updateTitle(id, title);
        return ResponseEntity.ok(QuizResponse.from(quiz));
    }

    @PatchMapping("/{id}/description")
    public ResponseEntity<QuizResponse> updateDescription(
        @PathVariable Long id,
        @RequestParam String description
    ) {
        Quiz quiz = quizService.updateDescription(id, description);
        return ResponseEntity.ok(QuizResponse.from(quiz));
    }

    @PatchMapping("/{id}/passing-score")
    public ResponseEntity<QuizResponse> updatePassingScore(
        @PathVariable Long id,
        @RequestParam Integer passingScore
    ) {
        Quiz quiz = quizService.updatePassingScore(id, passingScore);
        return ResponseEntity.ok(QuizResponse.from(quiz));
    }

    @PatchMapping("/{id}/time-limit")
    public ResponseEntity<QuizResponse> updateTimeLimit(
        @PathVariable Long id,
        @RequestParam Integer timeLimitMinutes
    ) {
        Quiz quiz = quizService.updateTimeLimit(id, timeLimitMinutes);
        return ResponseEntity.ok(QuizResponse.from(quiz));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Long id) {
        quizService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/force")
    public ResponseEntity<Void> forceDeleteQuiz(@PathVariable Long id) {
        quizService.forceDelete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countQuizzes() {
        return ResponseEntity.ok(quizService.count());
    }

    @GetMapping("/{id}/question-count")
    public ResponseEntity<Integer> getQuestionCount(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuestionCount(id));
    }

    @GetMapping("/{id}/has-time-limit")
    public ResponseEntity<Boolean> hasTimeLimit(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.hasTimeLimit(id));
    }
}
