package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.AdminCreateRequest;
import mephi.ormfinalnew.dto.request.AdminUpdateRequest;
import mephi.ormfinalnew.dto.response.AdminResponse;
import mephi.ormfinalnew.entity.Admin;
import mephi.ormfinalnew.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admins")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public ResponseEntity<List<AdminResponse>> getAllAdmins() {
        List<AdminResponse> admins = adminService.findAll().stream()
            .map(AdminResponse::from)
            .toList();

        return ResponseEntity.ok(admins);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminResponse> getAdminById(@PathVariable Long id) {
        Admin admin = adminService.findById(id);
        return ResponseEntity.ok(AdminResponse.from(admin));
    }

    @GetMapping("/by-email/{email}")
    public ResponseEntity<AdminResponse> getAdminByEmail(@PathVariable String email) {
        Admin admin = adminService.findByEmail(email)
            .orElseThrow(() -> new mephi.ormfinalnew.exception.EntityNotFoundException("Admin with email: " + email));

        return ResponseEntity.ok(AdminResponse.from(admin));
    }

    @GetMapping("/by-level/{level}")
    public ResponseEntity<List<AdminResponse>> getAdminsByMinLevel(@PathVariable Integer level) {
        List<AdminResponse> admins = adminService.findByAdminLevelGreaterThanEqual(level).stream()
            .map(AdminResponse::from)
            .toList();

        return ResponseEntity.ok(admins);
    }

    @GetMapping("/{id}/is-super-admin")
    public ResponseEntity<Boolean> checkIsSuperAdmin(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.isSuperAdmin(id));
    }

    @PostMapping
    public ResponseEntity<AdminResponse> createAdmin(@Valid @RequestBody AdminCreateRequest request) {
        Admin admin = adminService.create(
            request.name(),
            request.email(),
            request.password(),
            request.adminLevel()
        );

        if (request.department() != null) {
            admin.setDepartment(request.department());
            admin = adminService.save(admin);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(AdminResponse.from(admin));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdminResponse> updateAdmin(
        @PathVariable Long id,
        @Valid @RequestBody AdminUpdateRequest request
    ) {
        Admin admin = adminService.findById(id);

        if (request.name() != null) {
            admin.setName(request.name());
        }

        if (request.email() != null) {
            admin.setEmail(request.email());
        }

        if (request.password() != null) {
            admin.setPassword(request.password());
        }

        if (request.adminLevel() != null) {
            admin.setAdminLevel(request.adminLevel());
        }

        if (request.department() != null) {
            admin.setDepartment(request.department());
        }

        admin = adminService.save(admin);

        return ResponseEntity.ok(AdminResponse.from(admin));
    }

    @PatchMapping("/{id}/admin-level")
    public ResponseEntity<AdminResponse> updateAdminLevel(
        @PathVariable Long id,
        @RequestParam Integer adminLevel
    ) {
        Admin admin = adminService.updateAdminLevel(id, adminLevel);
        return ResponseEntity.ok(AdminResponse.from(admin));
    }

    @PatchMapping("/{id}/department")
    public ResponseEntity<AdminResponse> updateDepartment(
        @PathVariable Long id,
        @RequestParam String department
    ) {
        Admin admin = adminService.findById(id);
        admin.setDepartment(department);
        admin = adminService.save(admin);

        return ResponseEntity.ok(AdminResponse.from(admin));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable Long id) {
        adminService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countAdmins() {
        return ResponseEntity.ok(adminService.count());
    }
}
