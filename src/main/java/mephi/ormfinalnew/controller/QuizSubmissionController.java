package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.QuizSubmitRequest;
import mephi.ormfinalnew.dto.response.QuizSubmissionResponse;
import mephi.ormfinalnew.entity.QuizSubmission;
import mephi.ormfinalnew.service.QuizSubmissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/quiz-submissions")
public class QuizSubmissionController {
    private final QuizSubmissionService quizSubmissionService;

    public QuizSubmissionController(QuizSubmissionService quizSubmissionService) {
        this.quizSubmissionService = quizSubmissionService;
    }

    @GetMapping
    public ResponseEntity<List<QuizSubmissionResponse>> getAllQuizSubmissions() {
        List<QuizSubmissionResponse> submissions = quizSubmissionService.findAll().stream()
            .map(QuizSubmissionResponse::from)
            .toList();

        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizSubmissionResponse> getQuizSubmissionById(@PathVariable Long id) {
        QuizSubmission submission = quizSubmissionService.findByIdWithStudentAndQuiz(id);
        return ResponseEntity.ok(QuizSubmissionResponse.from(submission));
    }

    @GetMapping("/by-student/{studentId}")
    public ResponseEntity<List<QuizSubmissionResponse>> getQuizSubmissionsByStudent(@PathVariable Long studentId) {
        List<QuizSubmissionResponse> submissions = quizSubmissionService.findByStudentId(studentId).stream()
            .map(QuizSubmissionResponse::from)
            .toList();

        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/by-quiz/{quizId}")
    public ResponseEntity<List<QuizSubmissionResponse>> getQuizSubmissionsByQuiz(@PathVariable Long quizId) {
        List<QuizSubmissionResponse> submissions = quizSubmissionService.findByQuizId(quizId).stream()
            .map(QuizSubmissionResponse::from)
            .toList();

        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/by-student/{studentId}/passed")
    public ResponseEntity<List<QuizSubmissionResponse>> getPassedQuizzesByStudent(@PathVariable Long studentId) {
        List<QuizSubmissionResponse> submissions = quizSubmissionService.findPassedByStudentId(studentId).stream()
            .map(QuizSubmissionResponse::from)
            .toList();

        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/student/{studentId}/quiz/{quizId}/best")
    public ResponseEntity<QuizSubmissionResponse> getBestSubmission(
        @PathVariable Long studentId,
        @PathVariable Long quizId
    ) {
        Optional<QuizSubmission> submission = quizSubmissionService.findBestByStudentIdAndQuizId(studentId, quizId);
        return submission
            .map(s -> ResponseEntity.ok(QuizSubmissionResponse.from(s)))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<QuizSubmissionResponse> submitQuiz(@Valid @RequestBody QuizSubmitRequest request) {
        QuizSubmission submission = quizSubmissionService.submit(
            request.studentId(),
            request.quizId(),
            request.answers(),
            request.timeSpentSeconds()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(QuizSubmissionResponse.from(submission));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuizSubmission(@PathVariable Long id) {
        quizSubmissionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-student/{studentId}")
    public ResponseEntity<Void> deleteAllByStudent(@PathVariable Long studentId) {
        quizSubmissionService.deleteAllByStudentId(studentId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-quiz/{quizId}")
    public ResponseEntity<Void> deleteAllByQuiz(@PathVariable Long quizId) {
        quizSubmissionService.deleteAllByQuizId(quizId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countQuizSubmissions() {
        return ResponseEntity.ok(quizSubmissionService.count());
    }

    @GetMapping("/count/by-student/{studentId}")
    public ResponseEntity<Long> countByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(quizSubmissionService.countByStudentId(studentId));
    }

    @GetMapping("/student/{studentId}/quiz/{quizId}/passed")
    public ResponseEntity<Boolean> hasStudentPassedQuiz(
        @PathVariable Long studentId,
        @PathVariable Long quizId
    ) {
        return ResponseEntity.ok(quizSubmissionService.hasStudentPassedQuiz(studentId, quizId));
    }

    @GetMapping("/student/{studentId}/quiz/{quizId}/attempted")
    public ResponseEntity<Boolean> hasStudentAttemptedQuiz(
        @PathVariable Long studentId,
        @PathVariable Long quizId
    ) {
        return ResponseEntity.ok(quizSubmissionService.hasStudentAttemptedQuiz(studentId, quizId));
    }

    @GetMapping("/student/{studentId}/quiz/{quizId}/attempts")
    public ResponseEntity<Integer> getAttemptCount(
        @PathVariable Long studentId,
        @PathVariable Long quizId
    ) {
        return ResponseEntity.ok(quizSubmissionService.getAttemptCount(studentId, quizId));
    }

    @GetMapping("/student/{studentId}/quiz/{quizId}/best-score")
    public ResponseEntity<Double> getBestScore(
        @PathVariable Long studentId,
        @PathVariable Long quizId
    ) {
        Double score = quizSubmissionService.getBestScore(studentId, quizId);
        return ResponseEntity.ok(score != null ? score : 0.0);
    }

    @GetMapping("/by-quiz/{quizId}/average-percentage")
    public ResponseEntity<Double> getAveragePercentageByQuiz(@PathVariable Long quizId) {
        return quizSubmissionService.findAveragePercentageByQuizId(quizId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.ok(0.0));
    }
}
