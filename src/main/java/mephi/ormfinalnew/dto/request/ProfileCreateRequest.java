package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record ProfileCreateRequest(
    @NotNull(message = "User ID is required")
    Long userId,

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    String bio,

    @URL(message = "Avatar URL must be a valid URL")
    @Size(max = 500, message = "Avatar URL must not exceed 500 characters")
    String avatarUrl,

    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    String phoneNumber,

    @Size(max = 255, message = "Address must not exceed 255 characters")
    String address,

    @Size(max = 100, message = "City must not exceed 100 characters")
    String city,

    @Size(max = 100, message = "Country must not exceed 100 characters")
    String country
) {}
