package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Profile;
import mephi.ormfinalnew.entity.User;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.ProfileRepository;
import mephi.ormfinalnew.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileService(ProfileRepository profileRepository, UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    public Profile findById(Long id) {
        return profileRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Profile", id));
    }

    public Profile findByIdWithUser(Long id) {
        return profileRepository.findByIdWithUser(id)
            .orElseThrow(() -> new EntityNotFoundException("Profile", id));
    }

    public Optional<Profile> findByUserId(Long userId) {
        return profileRepository.findByUserId(userId);
    }

    public Profile getByUserId(Long userId) {
        return profileRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Profile for user: " + userId));
    }

    public List<Profile> findAll() {
        return profileRepository.findAll();
    }

    @Transactional
    public Profile createForUser(Long userId, String bio, String avatarUrl, String phoneNumber, String address) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User", userId));

        if (profileRepository.findByUserId(userId).isPresent()) {
            throw new DuplicateEntityException("Profile", "userId", userId.toString());
        }

        Profile profile = Profile.builder()
            .user(user)
            .bio(bio)
            .avatarUrl(avatarUrl)
            .phoneNumber(phoneNumber)
            .address(address)
            .build();

        return profileRepository.save(profile);
    }

    @Transactional
    public Profile save(Profile profile) {
        if (profile.getId() == null && profile.getUser() != null) {
            if (profileRepository.findByUserId(profile.getUser().getId()).isPresent()) {
                throw new DuplicateEntityException("Profile", "userId", profile.getUser().getId().toString());
            }
        }

        return profileRepository.save(profile);
    }

    @Transactional
    public Profile updateBio(Long profileId, String newBio) {
        Profile profile = findById(profileId);
        profile.setBio(newBio);

        return profileRepository.save(profile);
    }

    @Transactional
    public Profile updateAvatar(Long profileId, String newAvatarUrl) {
        Profile profile = findById(profileId);
        profile.setAvatarUrl(newAvatarUrl);

        return profileRepository.save(profile);
    }

    @Transactional
    public Profile updatePhoneNumber(Long profileId, String newPhoneNumber) {
        Profile profile = findById(profileId);
        profile.setPhoneNumber(newPhoneNumber);

        return profileRepository.save(profile);
    }

    @Transactional
    public Profile updateAddress(Long profileId, String newAddress) {
        Profile profile = findById(profileId);
        profile.setAddress(newAddress);

        return profileRepository.save(profile);
    }

    @Transactional
    public Profile update(Long profileId, String bio, String avatarUrl, String phoneNumber, String address) {
        Profile profile = findById(profileId);

        if (bio != null) {
            profile.setBio(bio);
        }

        if (avatarUrl != null) {
            profile.setAvatarUrl(avatarUrl);
        }

        if (phoneNumber != null) {
            profile.setPhoneNumber(phoneNumber);
        }

        if (address != null) {
            profile.setAddress(address);
        }

        return profileRepository.save(profile);
    }

    @Transactional
    public void delete(Long id) {
        if (!profileRepository.existsById(id)) {
            throw new EntityNotFoundException("Profile", id);
        }

        profileRepository.deleteById(id);
    }

    @Transactional
    public void deleteByUserId(Long userId) {
        Profile profile = getByUserId(userId);
        profileRepository.delete(profile);
    }

    public long count() {
        return profileRepository.count();
    }
}
