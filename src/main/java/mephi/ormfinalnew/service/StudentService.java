package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Student;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.StudentRepository;
import mephi.ormfinalnew.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class StudentService {
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public StudentService(StudentRepository studentRepository, UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Student", id));
    }

    public Student findByIdWithEnrollments(Long id) {
        return studentRepository.findByIdWithEnrollments(id)
            .orElseThrow(() -> new EntityNotFoundException("Student", id));
    }

    public Optional<Student> findByStudentNumber(String studentNumber) {
        return studentRepository.findByStudentNumber(studentNumber);
    }

    public Student getByStudentNumber(String studentNumber) {
        return studentRepository.findByStudentNumber(studentNumber)
            .orElseThrow(() -> new EntityNotFoundException("Student with number: " + studentNumber));
    }

    public Optional<Student> findByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public List<Student> findByCourseId(Long courseId) {
        return studentRepository.findByCourseId(courseId);
    }

    @Transactional
    public Student create(String name, String email, String password, String studentNumber) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateEntityException("User", "email", email);
        }

        if (studentNumber != null && studentRepository.findByStudentNumber(studentNumber).isPresent()) {
            throw new DuplicateEntityException("Student", "studentNumber", studentNumber);
        }

        Student student = Student.builder()
            .name(name)
            .email(email)
            .password(password)
            .role(UserRole.STUDENT)
            .studentNumber(studentNumber)
            .enrollmentDate(LocalDate.now())
            .build();

        return studentRepository.save(student);
    }

    @Transactional
    public Student save(Student student) {
        if (student.getId() == null) {
            if (userRepository.findByEmail(student.getEmail()).isPresent()) {
                throw new DuplicateEntityException("User", "email", student.getEmail());
            }

            if (
                student.getStudentNumber() != null &&
                studentRepository.findByStudentNumber(student.getStudentNumber()).isPresent()
            ) {
                throw new DuplicateEntityException("Student", "studentNumber", student.getStudentNumber());
            }

            if (student.getRole() == null) {
                student.setRole(UserRole.STUDENT);
            }

            if (student.getEnrollmentDate() == null) {
                student.setEnrollmentDate(LocalDate.now());
            }
        }

        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudentNumber(Long studentId, String newStudentNumber) {
        Student student = findById(studentId);

        if (newStudentNumber != null && !newStudentNumber.equals(student.getStudentNumber())) {
            if (studentRepository.findByStudentNumber(newStudentNumber).isPresent()) {
                throw new DuplicateEntityException("Student", "studentNumber", newStudentNumber);
            }
        }

        student.setStudentNumber(newStudentNumber);

        return studentRepository.save(student);
    }

    @Transactional
    public void delete(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new EntityNotFoundException("Student", id);
        }

        studentRepository.deleteById(id);
    }

    public long count() {
        return studentRepository.count();
    }
}
