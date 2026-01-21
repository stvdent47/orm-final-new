package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.ModuleCreateRequest;
import mephi.ormfinalnew.dto.request.ModuleUpdateRequest;
import mephi.ormfinalnew.dto.response.ModuleDetailResponse;
import mephi.ormfinalnew.dto.response.ModuleResponse;
import mephi.ormfinalnew.entity.Module;
import mephi.ormfinalnew.service.ModuleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
public class ModuleController {
    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @GetMapping
    public ResponseEntity<List<ModuleResponse>> getAllModules() {
        List<ModuleResponse> modules = moduleService.findAll().stream()
            .map(ModuleResponse::from)
            .toList();

        return ResponseEntity.ok(modules);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModuleResponse> getModuleById(@PathVariable Long id) {
        Module module = moduleService.findById(id);
        return ResponseEntity.ok(ModuleResponse.from(module));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<ModuleDetailResponse> getModuleDetails(@PathVariable Long id) {
//        Module module = moduleService.findByIdWithLessons(id);
//        module = moduleService.findByIdWithQuiz(id);
        Module finalModule = moduleService.findByIdWithLessons(id);

        return ResponseEntity.ok(ModuleDetailResponse.from(finalModule));
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<ModuleResponse>> getModulesByCourse(@PathVariable Long courseId) {
        List<ModuleResponse> modules = moduleService.findByCourseIdOrdered(courseId).stream()
            .map(ModuleResponse::from)
            .toList();

        return ResponseEntity.ok(modules);
    }

    @PostMapping
    public ResponseEntity<ModuleResponse> createModule(@Valid @RequestBody ModuleCreateRequest request) {
        Module module;
        if (request.orderIndex() != null) {
            module = moduleService.createAtPosition(
                request.courseId(),
                request.title(),
                request.description(),
                request.orderIndex()
            );
        }
        else {
            module = moduleService.create(
                request.courseId(),
                request.title(),
                request.description()
            );
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(ModuleResponse.from(module));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ModuleResponse> updateModule(
        @PathVariable Long id,
        @Valid @RequestBody ModuleUpdateRequest request
    ) {
        Module module = moduleService.findById(id);

        if (request.title() != null) {
            module = moduleService.updateTitle(id, request.title());
        }

        if (request.description() != null) {
            module = moduleService.updateDescription(id, request.description());
        }

        if (request.orderIndex() != null) {
            module = moduleService.moveToPosition(id, request.orderIndex());
        }

        return ResponseEntity.ok(ModuleResponse.from(module));
    }

    @PatchMapping("/{id}/title")
    public ResponseEntity<ModuleResponse> updateTitle(
        @PathVariable Long id,
        @RequestParam String title
    ) {
        Module module = moduleService.updateTitle(id, title);
        return ResponseEntity.ok(ModuleResponse.from(module));
    }

    @PatchMapping("/{id}/description")
    public ResponseEntity<ModuleResponse> updateDescription(
        @PathVariable Long id,
        @RequestParam String description
    ) {
        Module module = moduleService.updateDescription(id, description);
        return ResponseEntity.ok(ModuleResponse.from(module));
    }

    @PatchMapping("/{id}/position")
    public ResponseEntity<ModuleResponse> moveToPosition(
        @PathVariable Long id,
        @RequestParam Integer orderIndex
    ) {
        Module module = moduleService.moveToPosition(id, orderIndex);
        return ResponseEntity.ok(ModuleResponse.from(module));
    }

    @PutMapping("/by-course/{courseId}/reorder")
    public ResponseEntity<Void> reorderModules(
        @PathVariable Long courseId,
        @RequestBody List<Long> moduleIdsInOrder
    ) {
        moduleService.reorderModules(courseId, moduleIdsInOrder);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id) {
        moduleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/force")
    public ResponseEntity<Void> forceDeleteModule(@PathVariable Long id) {
        moduleService.forceDelete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countModules() {
        return ResponseEntity.ok(moduleService.count());
    }

    @GetMapping("/count/by-course/{courseId}")
    public ResponseEntity<Long> countModulesByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(moduleService.countByCourseId(courseId));
    }

    @GetMapping("/{id}/lesson-count")
    public ResponseEntity<Integer> getLessonCount(@PathVariable Long id) {
        return ResponseEntity.ok(moduleService.getLessonCount(id));
    }

    @GetMapping("/{id}/has-quiz")
    public ResponseEntity<Boolean> hasQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(moduleService.hasQuiz(id));
    }
}
