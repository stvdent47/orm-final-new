package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.CourseCreateRequest;
import mephi.ormfinalnew.dto.request.CourseUpdateRequest;
import mephi.ormfinalnew.dto.response.CourseDetailResponse;
import mephi.ormfinalnew.dto.response.CourseResponse;
import mephi.ormfinalnew.entity.Course;
import mephi.ormfinalnew.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        List<CourseResponse> courses = courseService.findAll().stream()
            .map(CourseResponse::from)
            .toList();

        return ResponseEntity.ok(courses);
    }

    @GetMapping("/published")
    public ResponseEntity<List<CourseResponse>> getPublishedCourses() {
        List<CourseResponse> courses = courseService.findPublished().stream()
            .map(CourseResponse::from)
            .toList();

        return ResponseEntity.ok(courses);
    }

    @GetMapping("/latest")
    public ResponseEntity<List<CourseResponse>> getLatestPublishedCourses() {
        List<CourseResponse> courses = courseService.findLatestPublished().stream()
            .map(CourseResponse::from)
            .toList();

        return ResponseEntity.ok(courses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id) {
        Course course = courseService.findByIdWithTeacherAndCategory(id);

        return ResponseEntity.ok(CourseResponse.from(course));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<CourseDetailResponse> getCourseDetails(@PathVariable Long id) {
//        Course course = courseService.findByIdWithModules(id);
//        course = courseService.findByIdWithTags(id);
//        course = courseService.findByIdWithTeacherAndCategory(id);
        Course finalCourse = courseService.findByIdWithModules(id);
        return ResponseEntity.ok(CourseDetailResponse.from(finalCourse));
    }

    @GetMapping("/by-teacher/{teacherId}")
    public ResponseEntity<List<CourseResponse>> getCoursesByTeacher(@PathVariable Long teacherId) {
        List<CourseResponse> courses = courseService.findByTeacherId(teacherId).stream()
            .map(CourseResponse::from)
            .toList();

        return ResponseEntity.ok(courses);
    }

    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<CourseResponse>> getCoursesByCategory(@PathVariable Long categoryId) {
        List<CourseResponse> courses = courseService.findByCategoryId(categoryId).stream()
            .map(CourseResponse::from)
            .toList();

        return ResponseEntity.ok(courses);
    }

    @GetMapping("/by-student/{studentId}")
    public ResponseEntity<List<CourseResponse>> getCoursesByStudent(@PathVariable Long studentId) {
        List<CourseResponse> courses = courseService.findByStudentId(studentId).stream()
            .map(CourseResponse::from)
            .toList();

        return ResponseEntity.ok(courses);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CourseResponse>> searchCourses(@RequestParam String title) {
        List<CourseResponse> courses = courseService.searchByTitle(title).stream()
            .map(CourseResponse::from)
            .toList();

        return ResponseEntity.ok(courses);
    }

    @GetMapping("/by-tags")
    public ResponseEntity<List<CourseResponse>> getCoursesByTags(@RequestParam List<String> tags) {
        List<CourseResponse> courses = courseService.findByTagNames(tags).stream()
            .map(CourseResponse::from)
            .toList();

        return ResponseEntity.ok(courses);
    }

    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CourseCreateRequest request) {
        Course course = courseService.create(
            request.title(),
            request.description(),
            request.teacherId(),
            request.categoryId()
        );

        if (request.durationHours() != null) {
            course.setDurationHours(request.durationHours());
        }

        if (request.startDate() != null) {
            course.setStartDate(request.startDate());
        }

        if (request.endDate() != null) {
            course.setEndDate(request.endDate());
        }

        course = courseService.save(course);

        if (request.tagIds() != null && !request.tagIds().isEmpty()) {
            course = courseService.setTags(course.getId(), request.tagIds());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(CourseResponse.from(course));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseResponse> updateCourse(
        @PathVariable Long id,
        @Valid @RequestBody CourseUpdateRequest request
    ) {
        Course course = courseService.findById(id);

        if (request.title() != null) {
            course = courseService.updateTitle(id, request.title());
        }

        if (request.description() != null) {
            course = courseService.updateDescription(id, request.description());
        }

        if (request.teacherId() != null) {
            course = courseService.assignTeacher(id, request.teacherId());
        }

        if (request.categoryId() != null) {
            course = courseService.assignCategory(id, request.categoryId());
        }

        if (request.durationHours() != null) {
            course.setDurationHours(request.durationHours());
            course = courseService.save(course);
        }

        if (request.startDate() != null) {
            course.setStartDate(request.startDate());
            course = courseService.save(course);
        }

        if (request.endDate() != null) {
            course.setEndDate(request.endDate());
            course = courseService.save(course);
        }

        if (request.isPublished() != null) {
            if (request.isPublished()) {
                course = courseService.publish(id);
            }
            else {
                course = courseService.unpublish(id);
            }
        }

        if (request.tagIds() != null) {
            course = courseService.setTags(id, request.tagIds());
        }

        return ResponseEntity.ok(CourseResponse.from(course));
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<CourseResponse> publishCourse(@PathVariable Long id) {
        Course course = courseService.publish(id);
        return ResponseEntity.ok(CourseResponse.from(course));
    }

    @PatchMapping("/{id}/unpublish")
    public ResponseEntity<CourseResponse> unpublishCourse(@PathVariable Long id) {
        Course course = courseService.unpublish(id);
        return ResponseEntity.ok(CourseResponse.from(course));
    }

    @PostMapping("/{id}/tags/{tagId}")
    public ResponseEntity<CourseResponse> addTag(@PathVariable Long id, @PathVariable Long tagId) {
        Course course = courseService.addTag(id, tagId);
        return ResponseEntity.ok(CourseResponse.from(course));
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    public ResponseEntity<CourseResponse> removeTag(@PathVariable Long id, @PathVariable Long tagId) {
        Course course = courseService.removeTag(id, tagId);
        return ResponseEntity.ok(CourseResponse.from(course));
    }

    @PutMapping("/{id}/tags")
    public ResponseEntity<CourseResponse> setTags(@PathVariable Long id, @RequestBody Set<Long> tagIds) {
        Course course = courseService.setTags(id, tagIds);
        return ResponseEntity.ok(CourseResponse.from(course));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
