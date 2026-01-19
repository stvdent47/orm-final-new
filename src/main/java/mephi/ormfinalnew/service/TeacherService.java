package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Teacher;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.TeacherRepository;
import mephi.ormfinalnew.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class TeacherService {
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;

    public TeacherService(TeacherRepository teacherRepository, UserRepository userRepository) {
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
    }

    public Teacher findById(Long id) {
        return teacherRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Teacher", id));
    }

    public Teacher findByIdWithCourses(Long id) {
        return teacherRepository.findByIdWithCourses(id)
            .orElseThrow(() -> new EntityNotFoundException("Teacher", id));
    }

    public Optional<Teacher> findByEmail(String email) {
        return teacherRepository.findByEmail(email);
    }

    public List<Teacher> findAll() {
        return teacherRepository.findAll();
    }

    public List<Teacher> findByDepartment(String department) {
        return teacherRepository.findByDepartment(department);
    }

    public List<Teacher> findByCategoryId(Long categoryId) {
        return teacherRepository.findByCategoryId(categoryId);
    }

    @Transactional
    public Teacher create(String name, String email, String password, String department, String specialization) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateEntityException("User", "email", email);
        }

        Teacher teacher = Teacher.builder()
            .name(name)
            .email(email)
            .password(password)
            .role(UserRole.TEACHER)
            .department(department)
            .specialization(specialization)
            .build();

        return teacherRepository.save(teacher);
    }

    @Transactional
    public Teacher save(Teacher teacher) {
        if (teacher.getId() == null) {
            if (userRepository.findByEmail(teacher.getEmail()).isPresent()) {
                throw new DuplicateEntityException("User", "email", teacher.getEmail());
            }

            if (teacher.getRole() == null) {
                teacher.setRole(UserRole.TEACHER);
            }
        }

        return teacherRepository.save(teacher);
    }

    @Transactional
    public Teacher updateDepartment(Long teacherId, String newDepartment) {
        Teacher teacher = findById(teacherId);
        teacher.setDepartment(newDepartment);

        return teacherRepository.save(teacher);
    }

    @Transactional
    public Teacher updateSpecialization(Long teacherId, String newSpecialization) {
        Teacher teacher = findById(teacherId);
        teacher.setSpecialization(newSpecialization);

        return teacherRepository.save(teacher);
    }

    @Transactional
    public void delete(Long id) {
        if (!teacherRepository.existsById(id)) {
            throw new EntityNotFoundException("Teacher", id);
        }

        teacherRepository.deleteById(id);
    }

    public long count() {
        return teacherRepository.count();
    }

    public int getCourseCount(Long teacherId) {
        Teacher teacher = findByIdWithCourses(teacherId);

        return teacher.getCourses().size();
    }
}
