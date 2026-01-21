package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.SubmissionCreateRequest;
import mephi.ormfinalnew.dto.request.SubmissionGradeRequest;
import mephi.ormfinalnew.dto.response.SubmissionResponse;
import mephi.ormfinalnew.entity.Submission;
import mephi.ormfinalnew.entity.enums.SubmissionStatus;
import mephi.ormfinalnew.service.SubmissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {
    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @GetMapping
    public ResponseEntity<List<SubmissionResponse>> getAllSubmissions() {
        List<SubmissionResponse> submissions = submissionService.findAll().stream()
            .map(SubmissionResponse::from)
            .toList();

        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubmissionResponse> getSubmissionById(@PathVariable Long id) {
        Submission submission = submissionService.findByIdWithStudentAndAssignment(id);
        return ResponseEntity.ok(SubmissionResponse.from(submission));
    }

    @GetMapping("/by-student/{studentId}")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsByStudent(@PathVariable Long studentId) {
        List<SubmissionResponse> submissions = submissionService.findByStudentIdWithAssignment(studentId).stream()
            .map(SubmissionResponse::from)
            .toList();

        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/by-assignment/{assignmentId}")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsByAssignment(@PathVariable Long assignmentId) {
        List<SubmissionResponse> submissions = submissionService.findByAssignmentIdWithStudent(assignmentId).stream()
            .map(SubmissionResponse::from)
            .toList();

        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/by-status/{status}")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsByStatus(@PathVariable SubmissionStatus status) {
        List<SubmissionResponse> submissions = submissionService.findByStatus(status).stream()
            .map(SubmissionResponse::from)
            .toList();

        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/pending-review")
    public ResponseEntity<List<SubmissionResponse>> getPendingReviewSubmissions() {
        List<SubmissionResponse> submissions = submissionService.findPendingReview().stream()
            .map(SubmissionResponse::from)
            .toList();

        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/student/{studentId}/assignment/{assignmentId}")
    public ResponseEntity<SubmissionResponse> getSubmissionByStudentAndAssignment(
        @PathVariable Long studentId,
        @PathVariable Long assignmentId
    ) {
        Optional<Submission> submission = submissionService.findByStudentIdAndAssignmentId(studentId, assignmentId);
        return submission
            .map(s -> ResponseEntity.ok(SubmissionResponse.from(s)))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<SubmissionResponse> submitAssignment(@Valid @RequestBody SubmissionCreateRequest request) {
        Submission submission = submissionService.submit(
            request.studentId(),
            request.assignmentId(),
            request.content()
        );

        if (request.fileUrl() != null) {
            submission.setFileUrl(request.fileUrl());
            submission = submissionService.save(submission);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(SubmissionResponse.from(submission));
    }

    @PostMapping("/resubmit")
    public ResponseEntity<SubmissionResponse> resubmitAssignment(@Valid @RequestBody SubmissionCreateRequest request) {
        Submission submission = submissionService.resubmit(
            request.studentId(),
            request.assignmentId(),
            request.content()
        );

        if (request.fileUrl() != null) {
            submission.setFileUrl(request.fileUrl());
            submission = submissionService.save(submission);
        }

        return ResponseEntity.ok(SubmissionResponse.from(submission));
    }

    @PostMapping("/{id}/grade")
    public ResponseEntity<SubmissionResponse> gradeSubmission(
        @PathVariable Long id,
        @Valid @RequestBody SubmissionGradeRequest request
    ) {
        Submission submission = submissionService.grade(id, request.score(), request.feedback());
        return ResponseEntity.ok(SubmissionResponse.from(submission));
    }

    @PatchMapping("/{id}/score")
    public ResponseEntity<SubmissionResponse> updateScore(
        @PathVariable Long id,
        @RequestParam Integer score
    ) {
        Submission submission = submissionService.updateScore(id, score);
        return ResponseEntity.ok(SubmissionResponse.from(submission));
    }

    @PatchMapping("/{id}/feedback")
    public ResponseEntity<SubmissionResponse> updateFeedback(
        @PathVariable Long id,
        @RequestBody String feedback
    ) {
        Submission submission = submissionService.updateFeedback(id, feedback);
        return ResponseEntity.ok(SubmissionResponse.from(submission));
    }

    @PatchMapping("/{id}/under-review")
    public ResponseEntity<SubmissionResponse> markAsUnderReview(@PathVariable Long id) {
        Submission submission = submissionService.markAsUnderReview(id);
        return ResponseEntity.ok(SubmissionResponse.from(submission));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubmission(@PathVariable Long id) {
        submissionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countSubmissions() {
        return ResponseEntity.ok(submissionService.count());
    }

    @GetMapping("/count/graded/by-student/{studentId}")
    public ResponseEntity<Long> countGradedByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(submissionService.countGradedByStudentId(studentId));
    }

    @GetMapping("/student/{studentId}/assignment/{assignmentId}/submitted")
    public ResponseEntity<Boolean> hasStudentSubmitted(
        @PathVariable Long studentId,
        @PathVariable Long assignmentId
    ) {
        return ResponseEntity.ok(submissionService.hasStudentSubmitted(studentId, assignmentId));
    }

    @GetMapping("/{id}/is-graded")
    public ResponseEntity<Boolean> isGraded(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.isGraded(id));
    }

    @GetMapping("/{id}/score-percentage")
    public ResponseEntity<Double> getScorePercentage(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getScorePercentage(id));
    }

    @GetMapping("/by-assignment/{assignmentId}/average-score")
    public ResponseEntity<Double> getAverageScoreByAssignment(@PathVariable Long assignmentId) {
        return submissionService.findAverageScoreByAssignmentId(assignmentId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.ok(0.0));
    }

    @GetMapping("/by-assignment/{assignmentId}/status-counts")
    public ResponseEntity<Map<SubmissionStatus, Long>> getStatusCountsByAssignment(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(submissionService.getStatusCountsByAssignmentId(assignmentId));
    }
}
