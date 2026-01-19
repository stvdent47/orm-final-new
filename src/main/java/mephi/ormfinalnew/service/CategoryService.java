package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Category;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Category", id));
    }

    public Category findByIdWithCourses(Long id) {
        return categoryRepository.findByIdWithCourses(id)
            .orElseThrow(() -> new EntityNotFoundException("Category", id));
    }

    public Optional<Category> findByName(String name) {
        return categoryRepository.findByName(name);
    }

    public Category getByName(String name) {
        return categoryRepository.findByName(name)
            .orElseThrow(() -> new EntityNotFoundException("Category with name: " + name));
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public List<Category> findAllWithCourses() {
        return categoryRepository.findAllWithCourses();
    }

    @Transactional
    public Category create(String name, String description) {
        if (categoryRepository.findByName(name).isPresent()) {
            throw new DuplicateEntityException("Category", "name", name);
        }

        Category category = Category.builder()
            .name(name)
            .description(description)
            .build();

        return categoryRepository.save(category);
    }

    @Transactional
    public Category save(Category category) {
        if (
            category.getId() == null &&
            categoryRepository.findByName(category.getName()).isPresent()
        ) {
            throw new DuplicateEntityException("Category", "name", category.getName());
        }

        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateName(Long categoryId, String newName) {
        Category category = findById(categoryId);

        if (!category.getName().equals(newName) && categoryRepository.findByName(newName).isPresent()) {
            throw new DuplicateEntityException("Category", "name", newName);
        }

        category.setName(newName);

        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateDescription(Long categoryId, String newDescription) {
        Category category = findById(categoryId);
        category.setDescription(newDescription);

        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findByIdWithCourses(id);

        if (!category.getCourses().isEmpty()) {
            throw new BusinessRuleException(
                "Cannot delete category with existing courses. " +
                "Please reassign or delete the courses first."
            );
        }

        categoryRepository.deleteById(id);
    }

    @Transactional
    public void forceDelete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new EntityNotFoundException("Category", id);
        }

        categoryRepository.deleteById(id);
    }

    public long count() {
        return categoryRepository.count();
    }

    public int getCourseCount(Long categoryId) {
        Category category = findByIdWithCourses(categoryId);

        return category.getCourses().size();
    }

    public boolean hasName(String name) {
        return categoryRepository.findByName(name).isPresent();
    }
}
