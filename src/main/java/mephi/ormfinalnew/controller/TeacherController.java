package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.TeacherCreateRequest;
import mephi.ormfinalnew.dto.request.TeacherUpdateRequest;
import mephi.ormfinalnew.dto.response.TeacherResponse;
import mephi.ormfinalnew.entity.Teacher;
import mephi.ormfinalnew.service.TeacherService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {
    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public ResponseEntity<List<TeacherResponse>> getAllTeachers() {
        List<TeacherResponse> teachers = teacherService.findAll().stream()
            .map(TeacherResponse::from)
            .toList();

        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeacherResponse> getTeacherById(@PathVariable Long id) {
        Teacher teacher = teacherService.findById(id);
        return ResponseEntity.ok(TeacherResponse.from(teacher));
    }

    @GetMapping("/by-department/{department}")
    public ResponseEntity<List<TeacherResponse>> getTeachersByDepartment(@PathVariable String department) {
        List<TeacherResponse> teachers = teacherService.findByDepartment(department).stream()
            .map(TeacherResponse::from)
            .toList();

        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<TeacherResponse>> getTeachersByCategory(@PathVariable Long categoryId) {
        List<TeacherResponse> teachers = teacherService.findByCategoryId(categoryId).stream()
            .map(TeacherResponse::from)
            .toList();

        return ResponseEntity.ok(teachers);
    }

    @PostMapping
    public ResponseEntity<TeacherResponse> createTeacher(@Valid @RequestBody TeacherCreateRequest request) {
        Teacher teacher = teacherService.create(
            request.name(),
            request.email(),
            request.password(),
            request.department(),
            request.specialization()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(TeacherResponse.from(teacher));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TeacherResponse> updateTeacher(
        @PathVariable Long id,
        @Valid @RequestBody TeacherUpdateRequest request
    ) {
        Teacher teacher = teacherService.findById(id);

        if (request.name() != null) {
            teacher.setName(request.name());
        }

        if (request.email() != null) {
            teacher.setEmail(request.email());
        }

        if (request.password() != null) {
            teacher.setPassword(request.password());
        }

        if (request.department() != null) {
            teacher.setDepartment(request.department());
        }

        if (request.specialization() != null) {
            teacher.setSpecialization(request.specialization());
        }

        if (request.bio() != null) {
            teacher.setBio(request.bio());
        }

        teacher = teacherService.save(teacher);
        return ResponseEntity.ok(TeacherResponse.from(teacher));
    }

    @PatchMapping("/{id}/department")
    public ResponseEntity<TeacherResponse> updateDepartment(
        @PathVariable Long id,
        @RequestParam String department
    ) {
        Teacher teacher = teacherService.updateDepartment(id, department);
        return ResponseEntity.ok(TeacherResponse.from(teacher));
    }

    @PatchMapping("/{id}/specialization")
    public ResponseEntity<TeacherResponse> updateSpecialization(
        @PathVariable Long id,
        @RequestParam String specialization
    ) {
        Teacher teacher = teacherService.updateSpecialization(id, specialization);
        return ResponseEntity.ok(TeacherResponse.from(teacher));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id) {
        teacherService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countTeachers() {
        return ResponseEntity.ok(teacherService.count());
    }

    @GetMapping("/{id}/course-count")
    public ResponseEntity<Integer> getCourseCount(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.getCourseCount(id));
    }
}
