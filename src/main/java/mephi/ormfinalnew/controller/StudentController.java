package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.StudentCreateRequest;
import mephi.ormfinalnew.dto.request.StudentUpdateRequest;
import mephi.ormfinalnew.dto.response.StudentResponse;
import mephi.ormfinalnew.entity.Student;
import mephi.ormfinalnew.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        List<StudentResponse> students = studentService.findAll().stream()
            .map(StudentResponse::from)
            .toList();

        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {
        Student student = studentService.findById(id);
        return ResponseEntity.ok(StudentResponse.from(student));
    }

    @GetMapping("/by-student-number/{studentNumber}")
    public ResponseEntity<StudentResponse> getStudentByStudentNumber(@PathVariable String studentNumber) {
        Student student = studentService.getByStudentNumber(studentNumber);
        return ResponseEntity.ok(StudentResponse.from(student));
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<StudentResponse>> getStudentsByCourse(@PathVariable Long courseId) {
        List<StudentResponse> students = studentService.findByCourseId(courseId).stream()
            .map(StudentResponse::from)
            .toList();

        return ResponseEntity.ok(students);
    }

    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody StudentCreateRequest request) {
        Student student = studentService.create(
            request.name(),
            request.email(),
            request.password(),
            request.studentNumber()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(StudentResponse.from(student));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(
        @PathVariable Long id,
        @Valid @RequestBody StudentUpdateRequest request
    ) {
        Student student = studentService.findById(id);

        if (request.name() != null) {
            student.setName(request.name());
        }

        if (request.email() != null) {
            student.setEmail(request.email());
        }

        if (request.password() != null) {
            student.setPassword(request.password());
        }

        if (request.studentNumber() != null) {
            studentService.updateStudentNumber(id, request.studentNumber());
            student = studentService.findById(id);
        }
        else {
            student = studentService.save(student);
        }

        return ResponseEntity.ok(StudentResponse.from(student));
    }

    @PatchMapping("/{id}/student-number")
    public ResponseEntity<StudentResponse> updateStudentNumber(
        @PathVariable Long id,
        @RequestParam String studentNumber
    ) {
        Student student = studentService.updateStudentNumber(id, studentNumber);
        return ResponseEntity.ok(StudentResponse.from(student));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countStudents() {
        return ResponseEntity.ok(studentService.count());
    }
}
