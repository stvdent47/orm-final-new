package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Admin;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.AdminRepository;
import mephi.ormfinalnew.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AdminService {
    private final AdminRepository adminRepository;
    private final UserRepository userRepository;

    public AdminService(AdminRepository adminRepository, UserRepository userRepository) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
    }

    public Admin findById(Long id) {
        return adminRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Admin", id));
    }

    public Optional<Admin> findByEmail(String email) {
        return adminRepository.findByEmail(email);
    }

    public List<Admin> findAll() {
        return adminRepository.findAll();
    }

    public List<Admin> findByAdminLevelGreaterThanEqual(Integer level) {
        return adminRepository.findByAdminLevelGreaterThanEqual(level);
    }

    @Transactional
    public Admin create(String name, String email, String password, Integer adminLevel) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateEntityException("User", "email", email);
        }

        Admin admin = Admin.builder()
            .name(name)
            .email(email)
            .password(password)
            .role(UserRole.ADMIN)
            .adminLevel(adminLevel != null ? adminLevel : 1)
            .build();

        return adminRepository.save(admin);
    }

    @Transactional
    public Admin save(Admin admin) {
        if (admin.getId() == null) {
            if (userRepository.findByEmail(admin.getEmail()).isPresent()) {
                throw new DuplicateEntityException("User", "email", admin.getEmail());
            }
            if (admin.getRole() == null) {
                admin.setRole(UserRole.ADMIN);
            }
            if (admin.getAdminLevel() == null) {
                admin.setAdminLevel(1);
            }
        }

        return adminRepository.save(admin);
    }

    @Transactional
    public Admin updateAdminLevel(Long adminId, Integer newLevel) {
        Admin admin = findById(adminId);
        admin.setAdminLevel(newLevel);

        return adminRepository.save(admin);
    }

    @Transactional
    public void delete(Long id) {
        if (!adminRepository.existsById(id)) {
            throw new EntityNotFoundException("Admin", id);
        }

        adminRepository.deleteById(id);
    }

    public long count() {
        return adminRepository.count();
    }

    public boolean isSuperAdmin(Long adminId) {
        Admin admin = findById(adminId);

        return admin.getAdminLevel() != null && admin.getAdminLevel() >= 10;
    }
}
