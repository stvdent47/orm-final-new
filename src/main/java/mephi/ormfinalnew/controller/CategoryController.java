package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.CategoryCreateRequest;
import mephi.ormfinalnew.dto.request.CategoryUpdateRequest;
import mephi.ormfinalnew.dto.response.CategoryDetailResponse;
import mephi.ormfinalnew.dto.response.CategoryResponse;
import mephi.ormfinalnew.entity.Category;
import mephi.ormfinalnew.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        List<CategoryResponse> categories = categoryService.findAll().stream()
            .map(CategoryResponse::from)
            .toList();

        return ResponseEntity.ok(categories);
    }

    @GetMapping("/with-courses")
    public ResponseEntity<List<CategoryDetailResponse>> getAllCategoriesWithCourses() {
        List<CategoryDetailResponse> categories = categoryService.findAllWithCourses().stream()
            .map(CategoryDetailResponse::from)
            .toList();

        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.findById(id);
        return ResponseEntity.ok(CategoryResponse.from(category));
    }

    @GetMapping("/{id}/detail")
    public ResponseEntity<CategoryDetailResponse> getCategoryDetailById(@PathVariable Long id) {
        Category category = categoryService.findByIdWithCourses(id);
        return ResponseEntity.ok(CategoryDetailResponse.from(category));
    }

    @GetMapping("/by-name/{name}")
    public ResponseEntity<CategoryResponse> getCategoryByName(@PathVariable String name) {
        Category category = categoryService.getByName(name);
        return ResponseEntity.ok(CategoryResponse.from(category));
    }

    @GetMapping("/{id}/course-count")
    public ResponseEntity<Integer> getCourseCountByCategory(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCourseCount(id));
    }

    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkCategoryExists(@RequestParam String name) {
        return ResponseEntity.ok(categoryService.hasName(name));
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryCreateRequest request) {
        Category category = categoryService.create(request.name(), request.description());
        return ResponseEntity.status(HttpStatus.CREATED).body(CategoryResponse.from(category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
        @PathVariable Long id,
        @Valid @RequestBody CategoryUpdateRequest request
    ) {
        Category category = categoryService.findById(id);

        if (request.name() != null) {
            category = categoryService.updateName(id, request.name());
        }

        if (request.description() != null) {
            category = categoryService.updateDescription(id, request.description());
        }

        return ResponseEntity.ok(CategoryResponse.from(category));
    }

    @PatchMapping("/{id}/name")
    public ResponseEntity<CategoryResponse> updateCategoryName(
        @PathVariable Long id,
        @RequestParam String name
    ) {
        Category category = categoryService.updateName(id, name);
        return ResponseEntity.ok(CategoryResponse.from(category));
    }

    @PatchMapping("/{id}/description")
    public ResponseEntity<CategoryResponse> updateCategoryDescription(
        @PathVariable Long id,
        @RequestParam String description
    ) {
        Category category = categoryService.updateDescription(id, description);
        return ResponseEntity.ok(CategoryResponse.from(category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/force")
    public ResponseEntity<Void> forceDeleteCategory(@PathVariable Long id) {
        categoryService.forceDelete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countCategories() {
        return ResponseEntity.ok(categoryService.count());
    }
}
