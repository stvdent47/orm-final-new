package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.User;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User findById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    public User findByIdWithProfile(Long id) {
        return userRepository.findByIdWithProfile(id)
            .orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    public User findByIdWithNotifications(Long id) {
        return userRepository.findByIdWithNotifications(id)
            .orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new EntityNotFoundException("User with email: " + email));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public boolean existsByEmail(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    @Transactional
    public User save(User user) {
        if (user.getId() == null && existsByEmail(user.getEmail())) {
            throw new DuplicateEntityException("User", "email", user.getEmail());
        }

        return userRepository.save(user);
    }

    @Transactional
    public User updateEmail(Long userId, String newEmail) {
        User user = findById(userId);

        if (!user.getEmail().equals(newEmail) && existsByEmail(newEmail)) {
            throw new DuplicateEntityException("User", "email", newEmail);
        }

        user.setEmail(newEmail);

        return userRepository.save(user);
    }

    @Transactional
    public User updateName(Long userId, String newName) {
        User user = findById(userId);
        user.setName(newName);

        return userRepository.save(user);
    }

    @Transactional
    public User updatePassword(Long userId, String newPassword) {
        User user = findById(userId);
        user.setPassword(newPassword);

        return userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User", id);
        }

        userRepository.deleteById(id);
    }

    public long count() {
        return userRepository.count();
    }
}
