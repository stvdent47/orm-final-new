package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Certificate;
import mephi.ormfinalnew.entity.Course;
import mephi.ormfinalnew.entity.Student;
import mephi.ormfinalnew.entity.enums.EnrollmentStatus;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.CertificateRepository;
import mephi.ormfinalnew.repository.CourseRepository;
import mephi.ormfinalnew.repository.EnrollmentRepository;
import mephi.ormfinalnew.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CertificateService {
    private final CertificateRepository certificateRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;

    public CertificateService(
        CertificateRepository certificateRepository,
        CourseRepository courseRepository,
        EnrollmentRepository enrollmentRepository,
        StudentRepository studentRepository
    ) {
        this.certificateRepository = certificateRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
    }

    public Certificate findById(Long id) {
        return certificateRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Certificate", id));
    }

    public Certificate findByIdWithStudentAndCourse(Long id) {
        return certificateRepository.findByIdWithStudentAndCourse(id)
            .orElseThrow(() -> new EntityNotFoundException("Certificate", id));
    }

    public Optional<Certificate> findByCertificateNumber(String certificateNumber) {
        return certificateRepository.findByCertificateNumber(certificateNumber);
    }

    public Certificate getByCertificateNumber(String certificateNumber) {
        return certificateRepository.findByCertificateNumber(certificateNumber)
            .orElseThrow(() -> new EntityNotFoundException("Certificate with number: " + certificateNumber));
    }

    public Optional<Certificate> findByStudentIdAndCourseId(Long studentId, Long courseId) {
        return certificateRepository.findByStudentIdAndCourseId(studentId, courseId);
    }

    public List<Certificate> findAll() {
        return certificateRepository.findAll();
    }

    public List<Certificate> findByStudentId(Long studentId) {
        return certificateRepository.findByStudentId(studentId);
    }

    public List<Certificate> findByCourseId(Long courseId) {
        return certificateRepository.findByCourseId(courseId);
    }

    public long countByStudentId(Long studentId) {
        return certificateRepository.countByStudentId(studentId);
    }

    @Transactional
    public Certificate issue(Long studentId, Long courseId, Double finalGrade) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student", studentId));

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new EntityNotFoundException("Course", courseId));

        if (certificateRepository.findByStudentIdAndCourseId(studentId, courseId).isPresent()) {
            throw new DuplicateEntityException(
                "Certificate", "student and course",
                studentId + " / " + courseId
            );
        }

        boolean hasCompletedCourse = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
            .map(e -> e.getStatus() == EnrollmentStatus.COMPLETED)
            .orElse(false);

        if (!hasCompletedCourse) {
            throw new BusinessRuleException("Student must complete the course before receiving a certificate");
        }

        String certificateNumber = generateCertificateNumber();

        Certificate certificate = Certificate.builder()
            .student(student)
            .course(course)
            .certificateNumber(certificateNumber)
            .issueDate(LocalDate.now())
            .finalGrade(finalGrade)
            .build();

        return certificateRepository.save(certificate);
    }

    @Transactional
    public Certificate save(Certificate certificate) {
        return certificateRepository.save(certificate);
    }

    @Transactional
    public Certificate updateFinalGrade(Long certificateId, Double newFinalGrade) {
        Certificate certificate = findById(certificateId);

        if (newFinalGrade != null && (newFinalGrade < 0 || newFinalGrade > 100)) {
            throw new BusinessRuleException("Final grade must be between 0 and 100");
        }

        certificate.setFinalGrade(newFinalGrade);

        return certificateRepository.save(certificate);
    }

    @Transactional
    public void revoke(Long certificateId) {
        if (!certificateRepository.existsById(certificateId)) {
            throw new EntityNotFoundException("Certificate", certificateId);
        }

        certificateRepository.deleteById(certificateId);
    }

    @Transactional
    public void delete(Long id) {
        if (!certificateRepository.existsById(id)) {
            throw new EntityNotFoundException("Certificate", id);
        }

        certificateRepository.deleteById(id);
    }

    public long count() {
        return certificateRepository.count();
    }

    public boolean hasCertificate(Long studentId, Long courseId) {
        return certificateRepository.findByStudentIdAndCourseId(studentId, courseId).isPresent();
    }

    public boolean isValidCertificate(String certificateNumber) {
        return certificateRepository.findByCertificateNumber(certificateNumber).isPresent();
    }

    private String generateCertificateNumber() {
        String baseNumber = UUID.randomUUID().toString().toUpperCase().substring(0, 8);
        String prefix = "CERT";
        String year = String.valueOf(LocalDate.now().getYear());

        return prefix + "-" + year + "-" + baseNumber;
    }

    @Transactional
    public Certificate issueIfEligible(Long studentId, Long courseId, Double finalGrade) {
        if (hasCertificate(studentId, courseId)) {
            return certificateRepository.findByStudentIdAndCourseId(studentId, courseId).get();
        }

        boolean hasCompletedCourse = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
            .map(e -> e.getStatus() == EnrollmentStatus.COMPLETED)
            .orElse(false);

        if (!hasCompletedCourse) {
            return null;
        }

        return issue(studentId, courseId, finalGrade);
    }
}
