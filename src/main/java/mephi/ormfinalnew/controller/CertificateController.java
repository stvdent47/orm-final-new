package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.CertificateIssueRequest;
import mephi.ormfinalnew.dto.request.CertificateUpdateRequest;
import mephi.ormfinalnew.dto.response.CertificateResponse;
import mephi.ormfinalnew.entity.Certificate;
import mephi.ormfinalnew.service.CertificateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {
    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping
    public ResponseEntity<List<CertificateResponse>> getAllCertificates() {
        List<CertificateResponse> certificates = certificateService.findAll().stream()
            .map(CertificateResponse::from)
            .toList();

        return ResponseEntity.ok(certificates);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CertificateResponse> getCertificateById(@PathVariable Long id) {
        Certificate certificate = certificateService.findByIdWithStudentAndCourse(id);
        return ResponseEntity.ok(CertificateResponse.from(certificate));
    }

    @GetMapping("/by-number/{certificateNumber}")
    public ResponseEntity<CertificateResponse> getCertificateByCertificateNumber(@PathVariable String certificateNumber) {
        Certificate certificate = certificateService.getByCertificateNumber(certificateNumber);
        return ResponseEntity.ok(CertificateResponse.from(certificate));
    }

    @GetMapping("/by-student/{studentId}")
    public ResponseEntity<List<CertificateResponse>> getCertificatesByStudentId(@PathVariable Long studentId) {
        List<CertificateResponse> certificates = certificateService.findByStudentId(studentId).stream()
            .map(CertificateResponse::from)
            .toList();

        return ResponseEntity.ok(certificates);
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<CertificateResponse>> getCertificatesByCourseId(@PathVariable Long courseId) {
        List<CertificateResponse> certificates = certificateService.findByCourseId(courseId).stream()
            .map(CertificateResponse::from)
            .toList();

        return ResponseEntity.ok(certificates);
    }

    @GetMapping("/verify/{certificateNumber}")
    public ResponseEntity<Boolean> verifyCertificate(@PathVariable String certificateNumber) {
        return ResponseEntity.ok(certificateService.isValidCertificate(certificateNumber));
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> checkCertificateExists(
        @RequestParam Long studentId,
        @RequestParam Long courseId
    ) {
        return ResponseEntity.ok(certificateService.hasCertificate(studentId, courseId));
    }

    @PostMapping
    public ResponseEntity<CertificateResponse> issueCertificate(@Valid @RequestBody CertificateIssueRequest request) {
        Certificate certificate = certificateService.issue(
            request.studentId(),
            request.courseId(),
            request.finalGrade()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(CertificateResponse.from(certificate));
    }

    @PostMapping("/issue")
    public ResponseEntity<CertificateResponse> issueCertificateByParams(
        @RequestParam Long studentId,
        @RequestParam Long courseId,
        @RequestParam(required = false) Double finalGrade
    ) {
        Certificate certificate = certificateService.issue(studentId, courseId, finalGrade);
        return ResponseEntity.status(HttpStatus.CREATED).body(CertificateResponse.from(certificate));
    }

    @PostMapping("/issue-if-eligible")
    public ResponseEntity<CertificateResponse> issueCertificateIfEligible(
        @RequestParam Long studentId,
        @RequestParam Long courseId,
        @RequestParam(required = false) Double finalGrade
    ) {
        Certificate certificate = certificateService.issueIfEligible(studentId, courseId, finalGrade);

        if (certificate == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(CertificateResponse.from(certificate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CertificateResponse> updateCertificate(
        @PathVariable Long id,
        @Valid @RequestBody CertificateUpdateRequest request
    ) {
        Certificate certificate = certificateService.updateFinalGrade(id, request.finalGrade());
        return ResponseEntity.ok(CertificateResponse.from(certificate));
    }

    @PatchMapping("/{id}/grade")
    public ResponseEntity<CertificateResponse> updateFinalGrade(
        @PathVariable Long id,
        @RequestParam Double finalGrade
    ) {
        Certificate certificate = certificateService.updateFinalGrade(id, finalGrade);
        return ResponseEntity.ok(CertificateResponse.from(certificate));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCertificate(@PathVariable Long id) {
        certificateService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/revoke")
    public ResponseEntity<Void> revokeCertificate(@PathVariable Long id) {
        certificateService.revoke(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countCertificates() {
        return ResponseEntity.ok(certificateService.count());
    }

    @GetMapping("/count/by-student/{studentId}")
    public ResponseEntity<Long> countCertificatesByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(certificateService.countByStudentId(studentId));
    }
}
