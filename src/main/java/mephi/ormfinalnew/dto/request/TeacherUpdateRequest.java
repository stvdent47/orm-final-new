package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record TeacherUpdateRequest(
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    @Email(message = "Invalid email format")
    String email,

    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    String password,

    @Size(max = 100, message = "Department must not exceed 100 characters")
    String department,

    @Size(max = 100, message = "Specialization must not exceed 100 characters")
    String specialization,

    @Size(max = 1000, message = "Bio must not exceed 1000 characters")
    String bio
) {}
