package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.AssignmentCreateRequest;
import mephi.ormfinalnew.dto.request.AssignmentUpdateRequest;
import mephi.ormfinalnew.dto.response.AssignmentDetailResponse;
import mephi.ormfinalnew.dto.response.AssignmentResponse;
import mephi.ormfinalnew.entity.Assignment;
import mephi.ormfinalnew.service.AssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {
    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public ResponseEntity<List<AssignmentResponse>> getAllAssignments() {
        List<AssignmentResponse> assignments = assignmentService.findAll().stream()
            .map(AssignmentResponse::from)
            .toList();

        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssignmentResponse> getAssignmentById(@PathVariable Long id) {
        Assignment assignment = assignmentService.findById(id);
        return ResponseEntity.ok(AssignmentResponse.from(assignment));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<AssignmentDetailResponse> getAssignmentDetails(@PathVariable Long id) {
        Assignment assignment = assignmentService.findByIdWithSubmissions(id);
        return ResponseEntity.ok(AssignmentDetailResponse.from(assignment));
    }

    @GetMapping("/by-lesson/{lessonId}")
    public ResponseEntity<List<AssignmentResponse>> getAssignmentsByLesson(@PathVariable Long lessonId) {
        List<AssignmentResponse> assignments = assignmentService.findByLessonId(lessonId).stream()
            .map(AssignmentResponse::from)
            .toList();

        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<AssignmentResponse>> getAssignmentsByCourse(@PathVariable Long courseId) {
        List<AssignmentResponse> assignments = assignmentService.findByCourseId(courseId).stream()
            .map(AssignmentResponse::from)
            .toList();

        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/overdue/by-student/{studentId}")
    public ResponseEntity<List<AssignmentResponse>> getOverdueAssignmentsByStudent(@PathVariable Long studentId) {
        List<AssignmentResponse> assignments = assignmentService.findOverdueByStudentId(studentId).stream()
            .map(AssignmentResponse::from)
            .toList();

        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<AssignmentResponse>> getUpcomingAssignments(@RequestParam(defaultValue = "7") int days) {
        List<AssignmentResponse> assignments = assignmentService.findUpcoming(days).stream()
            .map(AssignmentResponse::from)
            .toList();

        return ResponseEntity.ok(assignments);
    }

    @PostMapping
    public ResponseEntity<AssignmentResponse> createAssignment(@Valid @RequestBody AssignmentCreateRequest request) {
        Assignment assignment = assignmentService.create(
            request.lessonId(),
            request.title(),
            request.description(),
            request.dueDate(),
            request.maxScore() != null ? request.maxScore() : 100
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(AssignmentResponse.from(assignment));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssignmentResponse> updateAssignment(
        @PathVariable Long id,
        @Valid @RequestBody AssignmentUpdateRequest request
    ) {
        Assignment assignment = assignmentService.update(
            id,
            request.title(),
            request.description(),
            request.dueDate(),
            request.maxScore()
        );
        return ResponseEntity.ok(AssignmentResponse.from(assignment));
    }

    @PatchMapping("/{id}/title")
    public ResponseEntity<AssignmentResponse> updateTitle(
        @PathVariable Long id,
        @RequestParam String title
    ) {
        Assignment assignment = assignmentService.updateTitle(id, title);
        return ResponseEntity.ok(AssignmentResponse.from(assignment));
    }

    @PatchMapping("/{id}/due-date/extend")
    public ResponseEntity<AssignmentResponse> extendDueDate(
        @PathVariable Long id,
        @RequestParam int days
    ) {
        Assignment assignment = assignmentService.extendDueDate(id, days);
        return ResponseEntity.ok(AssignmentResponse.from(assignment));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
        assignmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/force")
    public ResponseEntity<Void> forceDeleteAssignment(@PathVariable Long id) {
        assignmentService.forceDelete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countAssignments() {
        return ResponseEntity.ok(assignmentService.count());
    }

    @GetMapping("/{id}/submission-count")
    public ResponseEntity<Integer> getSubmissionCount(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.getSubmissionCount(id));
    }

    @GetMapping("/{id}/is-overdue")
    public ResponseEntity<Boolean> isOverdue(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.isOverdue(id));
    }

    @GetMapping("/{id}/is-due-soon")
    public ResponseEntity<Boolean> isDueSoon(
        @PathVariable Long id,
        @RequestParam(defaultValue = "24") int hours
    ) {
        return ResponseEntity.ok(assignmentService.isDueSoon(id, hours));
    }
}
