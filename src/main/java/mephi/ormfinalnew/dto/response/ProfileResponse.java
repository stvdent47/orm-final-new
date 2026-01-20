package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Profile;

import java.time.LocalDateTime;

public record ProfileResponse(
    Long id,
    Long userId,
    String userName,
    String userEmail,
    String bio,
    String avatarUrl,
    String phoneNumber,
    String address,
    String city,
    String country,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static ProfileResponse from(Profile profile) {
        return new ProfileResponse(
            profile.getId(),
            profile.getUser() != null ? profile.getUser().getId() : null,
            profile.getUser() != null ? profile.getUser().getName() : null,
            profile.getUser() != null ? profile.getUser().getEmail() : null,
            profile.getBio(),
            profile.getAvatarUrl(),
            profile.getPhoneNumber(),
            profile.getAddress(),
            profile.getCity(),
            profile.getCountry(),
            profile.getCreatedAt(),
            profile.getUpdatedAt()
        );
    }
}
