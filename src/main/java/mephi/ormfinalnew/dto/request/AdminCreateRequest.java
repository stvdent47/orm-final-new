package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.*;

public record AdminCreateRequest(
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    String password,

    @Min(value = 1, message = "Admin level must be at least 1")
    @Max(value = 10, message = "Admin level must not exceed 10")
    Integer adminLevel,

    @Size(max = 100, message = "Department must not exceed 100 characters")
    String department
) {}
