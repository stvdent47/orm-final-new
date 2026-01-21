package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.CourseReviewCreateRequest;
import mephi.ormfinalnew.dto.request.CourseReviewUpdateRequest;
import mephi.ormfinalnew.dto.response.CourseReviewResponse;
import mephi.ormfinalnew.entity.CourseReview;
import mephi.ormfinalnew.service.CourseReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course-reviews")
public class CourseReviewController {
    private final CourseReviewService courseReviewService;

    public CourseReviewController(CourseReviewService courseReviewService) {
        this.courseReviewService = courseReviewService;
    }

    @GetMapping
    public ResponseEntity<List<CourseReviewResponse>> getAllCourseReviews() {
        List<CourseReviewResponse> reviews = courseReviewService.findAll().stream()
            .map(CourseReviewResponse::from)
            .toList();

        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseReviewResponse> getCourseReviewById(@PathVariable Long id) {
        CourseReview review = courseReviewService.findByIdWithStudentAndCourse(id);
        return ResponseEntity.ok(CourseReviewResponse.from(review));
    }

    @GetMapping("/by-student/{studentId}")
    public ResponseEntity<List<CourseReviewResponse>> getCourseReviewsByStudentId(@PathVariable Long studentId) {
        List<CourseReviewResponse> reviews = courseReviewService.findByStudentId(studentId).stream()
            .map(CourseReviewResponse::from)
            .toList();

        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<CourseReviewResponse>> getCourseReviewsByCourseId(@PathVariable Long courseId) {
        List<CourseReviewResponse> reviews = courseReviewService.findByCourseIdWithStudent(courseId).stream()
            .map(CourseReviewResponse::from)
            .toList();

        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/by-course/{courseId}/average-rating")
    public ResponseEntity<Double> getAverageRatingByCourseId(@PathVariable Long courseId) {
        Double averageRating = courseReviewService.getAverageRating(courseId);

        if (averageRating == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(averageRating);
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> checkReviewExists(@RequestParam Long studentId, @RequestParam Long courseId) {
        return ResponseEntity.ok(courseReviewService.hasStudentReviewedCourse(studentId, courseId));
    }

    @PostMapping
    public ResponseEntity<CourseReviewResponse> createCourseReview(@Valid @RequestBody CourseReviewCreateRequest request) {
        CourseReview review = courseReviewService.create(
            request.studentId(),
            request.courseId(),
            request.rating(),
            request.comment()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(CourseReviewResponse.from(review));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseReviewResponse> updateCourseReview(
        @PathVariable Long id,
        @Valid @RequestBody CourseReviewUpdateRequest request
    ) {
        CourseReview review = courseReviewService.update(id, request.rating(), request.comment());
        return ResponseEntity.ok(CourseReviewResponse.from(review));
    }

    @PatchMapping("/{id}/rating")
    public ResponseEntity<CourseReviewResponse> updateRating(@PathVariable Long id, @RequestParam Integer rating) {
        CourseReview review = courseReviewService.updateRating(id, rating);
        return ResponseEntity.ok(CourseReviewResponse.from(review));
    }

    @PatchMapping("/{id}/comment")
    public ResponseEntity<CourseReviewResponse> updateComment(@PathVariable Long id, @RequestParam String comment) {
        CourseReview review = courseReviewService.updateComment(id, comment);
        return ResponseEntity.ok(CourseReviewResponse.from(review));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourseReview(@PathVariable Long id) {
        courseReviewService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-student-and-course")
    public ResponseEntity<Void> deleteCourseReviewByStudentAndCourse(
        @RequestParam Long studentId,
        @RequestParam Long courseId
    ) {
        courseReviewService.deleteByStudentIdAndCourseId(studentId, courseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countCourseReviews() {
        return ResponseEntity.ok(courseReviewService.count());
    }

    @GetMapping("/count/by-course/{courseId}")
    public ResponseEntity<Long> countCourseReviewsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(courseReviewService.countByCourseId(courseId));
    }
}
