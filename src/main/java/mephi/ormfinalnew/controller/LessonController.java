package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.LessonCreateRequest;
import mephi.ormfinalnew.dto.request.LessonUpdateRequest;
import mephi.ormfinalnew.dto.response.LessonDetailResponse;
import mephi.ormfinalnew.dto.response.LessonResponse;
import mephi.ormfinalnew.entity.Lesson;
import mephi.ormfinalnew.service.LessonService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {
    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public ResponseEntity<List<LessonResponse>> getAllLessons() {
        List<LessonResponse> lessons = lessonService.findAll().stream()
            .map(LessonResponse::from)
            .toList();

        return ResponseEntity.ok(lessons);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonResponse> getLessonById(@PathVariable Long id) {
        Lesson lesson = lessonService.findById(id);
        return ResponseEntity.ok(LessonResponse.from(lesson));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<LessonDetailResponse> getLessonDetails(@PathVariable Long id) {
        Lesson lesson = lessonService.findByIdWithAssignments(id);
        return ResponseEntity.ok(LessonDetailResponse.from(lesson));
    }

    @GetMapping("/by-module/{moduleId}")
    public ResponseEntity<List<LessonResponse>> getLessonsByModule(@PathVariable Long moduleId) {
        List<LessonResponse> lessons = lessonService.findByModuleIdOrdered(moduleId).stream()
            .map(LessonResponse::from)
            .toList();

        return ResponseEntity.ok(lessons);
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<LessonResponse>> getLessonsByCourse(@PathVariable Long courseId) {
        List<LessonResponse> lessons = lessonService.findByCourseIdOrdered(courseId).stream()
            .map(LessonResponse::from)
            .toList();

        return ResponseEntity.ok(lessons);
    }

    @PostMapping
    public ResponseEntity<LessonResponse> createLesson(@Valid @RequestBody LessonCreateRequest request) {
        Lesson lesson;
        if (request.orderIndex() != null) {
            lesson = lessonService.createAtPosition(
                request.moduleId(),
                request.title(),
                request.content(),
                request.videoUrl(),
                request.orderIndex()
            );
        }
        else {
            lesson = lessonService.create(
                request.moduleId(),
                request.title(),
                request.content(),
                request.videoUrl()
            );
        }

        if (request.durationMinutes() != null) {
            lesson.setDurationMinutes(request.durationMinutes());
            lesson = lessonService.save(lesson);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(LessonResponse.from(lesson));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LessonResponse> updateLesson(
        @PathVariable Long id,
        @Valid @RequestBody LessonUpdateRequest request
    ) {
        Lesson lesson = lessonService.findById(id);

        if (request.title() != null || request.content() != null || request.videoUrl() != null) {
            lesson = lessonService.update(
                id,
                request.title() != null ? request.title() : lesson.getTitle(),
                request.content() != null ? request.content() : lesson.getContent(),
                request.videoUrl() != null ? request.videoUrl() : lesson.getVideoUrl()
            );
        }
        if (request.orderIndex() != null) {
            lesson = lessonService.moveToPosition(id, request.orderIndex());
        }

        if (request.durationMinutes() != null) {
            lesson.setDurationMinutes(request.durationMinutes());
            lesson = lessonService.save(lesson);
        }

        if (request.moduleId() != null) {
            lesson = lessonService.moveToModule(id, request.moduleId());
        }

        return ResponseEntity.ok(LessonResponse.from(lesson));
    }

    @PatchMapping("/{id}/title")
    public ResponseEntity<LessonResponse> updateTitle(
        @PathVariable Long id,
        @RequestParam String title
    ) {
        Lesson lesson = lessonService.updateTitle(id, title);
        return ResponseEntity.ok(LessonResponse.from(lesson));
    }

    @PatchMapping("/{id}/content")
    public ResponseEntity<LessonResponse> updateContent(
        @PathVariable Long id,
        @RequestBody String content
    ) {
        Lesson lesson = lessonService.updateContent(id, content);
        return ResponseEntity.ok(LessonResponse.from(lesson));
    }

    @PatchMapping("/{id}/video-url")
    public ResponseEntity<LessonResponse> updateVideoUrl(
        @PathVariable Long id,
        @RequestParam String videoUrl
    ) {
        Lesson lesson = lessonService.updateVideoUrl(id, videoUrl);
        return ResponseEntity.ok(LessonResponse.from(lesson));
    }

    @PatchMapping("/{id}/position")
    public ResponseEntity<LessonResponse> moveToPosition(
        @PathVariable Long id,
        @RequestParam Integer orderIndex
    ) {
        Lesson lesson = lessonService.moveToPosition(id, orderIndex);
        return ResponseEntity.ok(LessonResponse.from(lesson));
    }

    @PatchMapping("/{id}/module")
    public ResponseEntity<LessonResponse> moveToModule(
        @PathVariable Long id,
        @RequestParam Long moduleId
    ) {
        Lesson lesson = lessonService.moveToModule(id, moduleId);
        return ResponseEntity.ok(LessonResponse.from(lesson));
    }

    @PutMapping("/by-module/{moduleId}/reorder")
    public ResponseEntity<Void> reorderLessons(
        @PathVariable Long moduleId,
        @RequestBody List<Long> lessonIdsInOrder
    ) {
        lessonService.reorderLessons(moduleId, lessonIdsInOrder);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/force")
    public ResponseEntity<Void> forceDeleteLesson(@PathVariable Long id) {
        lessonService.forceDelete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countLessons() {
        return ResponseEntity.ok(lessonService.count());
    }

    @GetMapping("/count/by-module/{moduleId}")
    public ResponseEntity<Long> countLessonsByModule(@PathVariable Long moduleId) {
        return ResponseEntity.ok(lessonService.countByModuleId(moduleId));
    }

    @GetMapping("/{id}/assignment-count")
    public ResponseEntity<Integer> getAssignmentCount(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.getAssignmentCount(id));
    }
}
