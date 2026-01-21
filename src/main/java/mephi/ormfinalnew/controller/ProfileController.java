package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.ProfileCreateRequest;
import mephi.ormfinalnew.dto.request.ProfileUpdateRequest;
import mephi.ormfinalnew.dto.response.ProfileResponse;
import mephi.ormfinalnew.entity.Profile;
import mephi.ormfinalnew.service.ProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<List<ProfileResponse>> getAllProfiles() {
        List<ProfileResponse> profiles = profileService.findAll().stream()
            .map(ProfileResponse::from)
            .toList();

        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileResponse> getProfileById(@PathVariable Long id) {
        Profile profile = profileService.findByIdWithUser(id);
        return ResponseEntity.ok(ProfileResponse.from(profile));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ProfileResponse> getProfileByUserId(@PathVariable Long userId) {
        Profile profile = profileService.getByUserId(userId);
        return ResponseEntity.ok(ProfileResponse.from(profile));
    }

    @PostMapping
    public ResponseEntity<ProfileResponse> createProfile(@Valid @RequestBody ProfileCreateRequest request) {
        Profile profile = profileService.createForUser(
            request.userId(),
            request.bio(),
            request.avatarUrl(),
            request.phoneNumber(),
            request.address()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(ProfileResponse.from(profile));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfileResponse> updateProfile(
        @PathVariable Long id,
        @Valid @RequestBody ProfileUpdateRequest request
    ) {
        Profile profile = profileService.findById(id);

        if (request.bio() != null) {
            profile.setBio(request.bio());
        }

        if (request.avatarUrl() != null) {
            profile.setAvatarUrl(request.avatarUrl());
        }

        if (request.phoneNumber() != null) {
            profile.setPhoneNumber(request.phoneNumber());
        }

        if (request.address() != null) {
            profile.setAddress(request.address());
        }

        if (request.city() != null) {
            profile.setCity(request.city());
        }

        if (request.country() != null) {
            profile.setCountry(request.country());
        }

        profile = profileService.save(profile);

        return ResponseEntity.ok(ProfileResponse.from(profile));
    }

    @PatchMapping("/{id}/bio")
    public ResponseEntity<ProfileResponse> updateBio(
        @PathVariable Long id,
        @RequestParam String bio
    ) {
        Profile profile = profileService.updateBio(id, bio);
        return ResponseEntity.ok(ProfileResponse.from(profile));
    }

    @PatchMapping("/{id}/avatar")
    public ResponseEntity<ProfileResponse> updateAvatar(
        @PathVariable Long id,
        @RequestParam String avatarUrl
    ) {
        Profile profile = profileService.updateAvatar(id, avatarUrl);
        return ResponseEntity.ok(ProfileResponse.from(profile));
    }

    @PatchMapping("/{id}/phone")
    public ResponseEntity<ProfileResponse> updatePhoneNumber(
        @PathVariable Long id,
        @RequestParam String phoneNumber
    ) {
        Profile profile = profileService.updatePhoneNumber(id, phoneNumber);
        return ResponseEntity.ok(ProfileResponse.from(profile));
    }

    @PatchMapping("/{id}/address")
    public ResponseEntity<ProfileResponse> updateAddress(
        @PathVariable Long id,
        @RequestParam String address
    ) {
        Profile profile = profileService.updateAddress(id, address);
        return ResponseEntity.ok(ProfileResponse.from(profile));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        profileService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-user/{userId}")
    public ResponseEntity<Void> deleteProfileByUserId(@PathVariable Long userId) {
        profileService.deleteByUserId(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countProfiles() {
        return ResponseEntity.ok(profileService.count());
    }
}
