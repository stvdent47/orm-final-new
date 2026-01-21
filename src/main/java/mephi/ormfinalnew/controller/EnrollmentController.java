package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.EnrollmentCreateRequest;
import mephi.ormfinalnew.dto.request.EnrollmentUpdateRequest;
import mephi.ormfinalnew.dto.response.EnrollmentResponse;
import mephi.ormfinalnew.entity.Enrollment;
import mephi.ormfinalnew.entity.enums.EnrollmentStatus;
import mephi.ormfinalnew.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public ResponseEntity<List<EnrollmentResponse>> getAllEnrollments() {
        List<EnrollmentResponse> enrollments = enrollmentService.findAll().stream()
            .map(EnrollmentResponse::from)
            .toList();

        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponse> getEnrollmentById(@PathVariable Long id) {
        Enrollment enrollment = enrollmentService.findByIdWithStudentAndCourse(id);
        return ResponseEntity.ok(EnrollmentResponse.from(enrollment));
    }

    @GetMapping("/by-student/{studentId}")
    public ResponseEntity<List<EnrollmentResponse>> getEnrollmentsByStudentId(@PathVariable Long studentId) {
        List<EnrollmentResponse> enrollments = enrollmentService.findByStudentId(studentId).stream()
            .map(EnrollmentResponse::from)
            .toList();

        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<EnrollmentResponse>> getEnrollmentsByCourseId(@PathVariable Long courseId) {
        List<EnrollmentResponse> enrollments = enrollmentService.findByCourseId(courseId).stream()
            .map(EnrollmentResponse::from)
            .toList();

        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/by-status/{status}")
    public ResponseEntity<List<EnrollmentResponse>> getEnrollmentsByStatus(@PathVariable EnrollmentStatus status) {
        List<EnrollmentResponse> enrollments = enrollmentService.findByStatus(status).stream()
            .map(EnrollmentResponse::from)
            .toList();

        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/active/by-student/{studentId}")
    public ResponseEntity<List<EnrollmentResponse>> getActiveEnrollmentsByStudentId(@PathVariable Long studentId) {
        List<EnrollmentResponse> enrollments = enrollmentService.findActiveByStudentId(studentId).stream()
            .map(EnrollmentResponse::from)
            .toList();

        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/active/by-course/{courseId}")
    public ResponseEntity<List<EnrollmentResponse>> getActiveEnrollmentsByCourseId(@PathVariable Long courseId) {
        List<EnrollmentResponse> enrollments = enrollmentService.findActiveByCourseId(courseId).stream()
            .map(EnrollmentResponse::from)
            .toList();

        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> checkEnrollment(
        @RequestParam Long studentId,
        @RequestParam Long courseId
    ) {
        return ResponseEntity.ok(enrollmentService.isStudentEnrolled(studentId, courseId));
    }

    @GetMapping("/check-active")
    public ResponseEntity<Boolean> checkActiveEnrollment(
        @RequestParam Long studentId,
        @RequestParam Long courseId
    ) {
        return ResponseEntity.ok(enrollmentService.isStudentActivelyEnrolled(studentId, courseId));
    }

    @GetMapping("/check-completed")
    public ResponseEntity<Boolean> checkCompletedEnrollment(
        @RequestParam Long studentId,
        @RequestParam Long courseId
    ) {
        return ResponseEntity.ok(enrollmentService.hasStudentCompletedCourse(studentId, courseId));
    }

    @PostMapping
    public ResponseEntity<EnrollmentResponse> createEnrollment(@Valid @RequestBody EnrollmentCreateRequest request) {
        Enrollment enrollment = enrollmentService.enrollStudent(request.studentId(), request.courseId());
        return ResponseEntity.status(HttpStatus.CREATED).body(EnrollmentResponse.from(enrollment));
    }

    @PostMapping("/enroll")
    public ResponseEntity<EnrollmentResponse> enrollStudent(
        @RequestParam Long studentId,
        @RequestParam Long courseId
    ) {
        Enrollment enrollment = enrollmentService.enrollStudent(studentId, courseId);
        return ResponseEntity.status(HttpStatus.CREATED).body(EnrollmentResponse.from(enrollment));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EnrollmentResponse> updateEnrollment(
        @PathVariable Long id,
        @Valid @RequestBody EnrollmentUpdateRequest request
    ) {
        Enrollment enrollment = enrollmentService.findById(id);

        if (request.status() != null) {
            enrollment = enrollmentService.updateStatus(id, request.status());
        }

        if (request.progress() != null) {
            enrollment = enrollmentService.updateProgress(id, request.progress());
        }

        return ResponseEntity.ok(EnrollmentResponse.from(enrollment));
    }

    @PatchMapping("/{id}/progress")
    public ResponseEntity<EnrollmentResponse> updateProgress(
        @PathVariable Long id,
        @RequestParam Integer progress
    ) {
        Enrollment enrollment = enrollmentService.updateProgress(id, progress);
        return ResponseEntity.ok(EnrollmentResponse.from(enrollment));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EnrollmentResponse> updateStatus(
        @PathVariable Long id,
        @RequestParam EnrollmentStatus status
    ) {
        Enrollment enrollment = enrollmentService.updateStatus(id, status);
        return ResponseEntity.ok(EnrollmentResponse.from(enrollment));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<EnrollmentResponse> completeEnrollment(@PathVariable Long id) {
        Enrollment enrollment = enrollmentService.complete(id);
        return ResponseEntity.ok(EnrollmentResponse.from(enrollment));
    }

    @PostMapping("/{id}/drop")
    public ResponseEntity<EnrollmentResponse> dropEnrollment(@PathVariable Long id) {
        Enrollment enrollment = enrollmentService.drop(id);
        return ResponseEntity.ok(EnrollmentResponse.from(enrollment));
    }

    @PostMapping("/{id}/suspend")
    public ResponseEntity<EnrollmentResponse> suspendEnrollment(@PathVariable Long id) {
        Enrollment enrollment = enrollmentService.suspend(id);
        return ResponseEntity.ok(EnrollmentResponse.from(enrollment));
    }

    @PostMapping("/{id}/reactivate")
    public ResponseEntity<EnrollmentResponse> reactivateEnrollment(@PathVariable Long id) {
        Enrollment enrollment = enrollmentService.reactivate(id);
        return ResponseEntity.ok(EnrollmentResponse.from(enrollment));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {
        enrollmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/unenroll")
    public ResponseEntity<Void> unenrollStudent(
        @RequestParam Long studentId,
        @RequestParam Long courseId
    ) {
        enrollmentService.unenroll(studentId, courseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countEnrollments() {
        return ResponseEntity.ok(enrollmentService.count());
    }

    @GetMapping("/count/by-course/{courseId}")
    public ResponseEntity<Long> countEnrollmentsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.countByCourseId(courseId));
    }

    @GetMapping("/count/active/by-course/{courseId}")
    public ResponseEntity<Long> countActiveEnrollmentsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.countActiveStudentsByCourseId(courseId));
    }
}
