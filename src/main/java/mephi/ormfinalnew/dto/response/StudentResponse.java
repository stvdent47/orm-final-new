package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Student;
import mephi.ormfinalnew.entity.enums.UserRole;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StudentResponse(
    Long id,
    String name,
    String email,
    UserRole role,
    String studentNumber,
    LocalDate enrollmentDate,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(
            student.getId(),
            student.getName(),
            student.getEmail(),
            student.getRole(),
            student.getStudentNumber(),
            student.getEnrollmentDate(),
            student.getCreatedAt(),
            student.getUpdatedAt()
        );
    }
}
