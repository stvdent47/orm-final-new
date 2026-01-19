package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Course;
import mephi.ormfinalnew.entity.Enrollment;
import mephi.ormfinalnew.entity.Student;
import mephi.ormfinalnew.entity.enums.EnrollmentStatus;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.CourseRepository;
import mephi.ormfinalnew.repository.EnrollmentRepository;
import mephi.ormfinalnew.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;

    public EnrollmentService(
        CourseRepository courseRepository,
        EnrollmentRepository enrollmentRepository,
        StudentRepository studentRepository
    ) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
    }

    public Enrollment findById(Long id) {
        return enrollmentRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Enrollment", id));
    }

    public Enrollment findByIdWithStudentAndCourse(Long id) {
        return enrollmentRepository.findByIdWithStudentAndCourse(id)
            .orElseThrow(() -> new EntityNotFoundException("Enrollment", id));
    }

    public Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId) {
        return enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);
    }

    public List<Enrollment> findAll() {
        return enrollmentRepository.findAll();
    }

    public List<Enrollment> findByStudentId(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    public List<Enrollment> findByCourseId(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }

    public List<Enrollment> findByStatus(EnrollmentStatus status) {
        return enrollmentRepository.findByStatus(status);
    }

    public List<Enrollment> findActiveByStudentId(Long studentId) {
        return enrollmentRepository.findByStudentIdAndStatus(studentId, EnrollmentStatus.ACTIVE);
    }

    public List<Enrollment> findActiveByCourseId(Long courseId) {
        return enrollmentRepository.findByCourseIdAndStatus(courseId, EnrollmentStatus.ACTIVE);
    }

    public long countByCourseId(Long courseId) {
        return enrollmentRepository.countByCourseId(courseId);
    }

    public long countActiveStudentsByCourseId(Long courseId) {
        return enrollmentRepository.countByCourseIdAndStatus(courseId, EnrollmentStatus.ACTIVE);
    }

    @Transactional
    public Enrollment enrollStudent(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student", studentId));

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new EntityNotFoundException("Course", courseId));

        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new DuplicateEntityException("Enrollment", "student and course", studentId + " / " + courseId);
        }

        Enrollment enrollment = Enrollment.builder()
            .student(student)
            .course(course)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(0)
            .build();

        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public Enrollment save(Enrollment enrollment) {
        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public Enrollment updateProgress(Long enrollmentId, Integer newProgress) {
        Enrollment enrollment = findById(enrollmentId);

        if (newProgress < 0 || newProgress > 100) {
            throw new BusinessRuleException("Progress must be between 0 and 100");
        }

        enrollment.setProgress(newProgress);

        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public Enrollment updateStatus(Long enrollmentId, EnrollmentStatus newStatus) {
        Enrollment enrollment = findById(enrollmentId);
        enrollment.setStatus(newStatus);

        if (newStatus == EnrollmentStatus.COMPLETED) {
            enrollment.setCompletionDate(LocalDate.now());
            enrollment.setProgress(100);
        }

        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public Enrollment complete(Long enrollmentId) {
        return updateStatus(enrollmentId, EnrollmentStatus.COMPLETED);
    }

    @Transactional
    public Enrollment drop(Long enrollmentId) {
        return updateStatus(enrollmentId, EnrollmentStatus.DROPPED);
    }

    @Transactional
    public Enrollment suspend(Long enrollmentId) {
        return updateStatus(enrollmentId, EnrollmentStatus.SUSPENDED);
    }

    @Transactional
    public Enrollment reactivate(Long enrollmentId) {
        Enrollment enrollment = findById(enrollmentId);

        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
            throw new BusinessRuleException("Cannot reactivate a completed enrollment");
        }

        enrollment.setStatus(EnrollmentStatus.ACTIVE);

        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void unenroll(Long studentId, Long courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
            .orElseThrow(() -> new EntityNotFoundException("Enrollment for student " + studentId + " and course " + courseId));

        enrollmentRepository.delete(enrollment);
    }

    @Transactional
    public void delete(Long id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new EntityNotFoundException("Enrollment", id);
        }

        enrollmentRepository.deleteById(id);
    }

    public long count() {
        return enrollmentRepository.count();
    }

    public boolean isStudentEnrolled(Long studentId, Long courseId) {
        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }

    public boolean isStudentActivelyEnrolled(Long studentId, Long courseId) {
        Optional<Enrollment> enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);

        return enrollment.map(e -> e.getStatus() == EnrollmentStatus.ACTIVE).orElse(false);
    }

    public boolean hasStudentCompletedCourse(Long studentId, Long courseId) {
        Optional<Enrollment> enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);

        return enrollment.map(e -> e.getStatus() == EnrollmentStatus.COMPLETED).orElse(false);
    }
}
