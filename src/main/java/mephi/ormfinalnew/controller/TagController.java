package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.TagCreateRequest;
import mephi.ormfinalnew.dto.request.TagUpdateRequest;
import mephi.ormfinalnew.dto.response.TagResponse;
import mephi.ormfinalnew.entity.Tag;
import mephi.ormfinalnew.service.TagService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/tags")
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public ResponseEntity<List<TagResponse>> getAllTags() {
        List<TagResponse> tags = tagService.findAll().stream()
            .map(TagResponse::from)
            .toList();

        return ResponseEntity.ok(tags);
    }

    @GetMapping("/names")
    public ResponseEntity<Set<String>> getAllTagNames() {
        return ResponseEntity.ok(tagService.getAllTagNames());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagResponse> getTagById(@PathVariable Long id) {
        Tag tag = tagService.findById(id);
        return ResponseEntity.ok(TagResponse.from(tag));
    }

    @GetMapping("/by-name/{name}")
    public ResponseEntity<TagResponse> getTagByName(@PathVariable String name) {
        Tag tag = tagService.getByName(name);
        return ResponseEntity.ok(TagResponse.from(tag));
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<TagResponse>> getTagsByCourseId(@PathVariable Long courseId) {
        List<TagResponse> tags = tagService.findByCourseId(courseId).stream()
            .map(TagResponse::from)
            .toList();

        return ResponseEntity.ok(tags);
    }

    @GetMapping("/by-names")
    public ResponseEntity<List<TagResponse>> getTagsByNames(@RequestParam Set<String> names) {
        List<TagResponse> tags = tagService.findByNames(names).stream()
            .map(TagResponse::from)
            .toList();

        return ResponseEntity.ok(tags);
    }

    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkTagExists(@RequestParam String name) {
        return ResponseEntity.ok(tagService.hasName(name));
    }

    @PostMapping
    public ResponseEntity<TagResponse> createTag(@Valid @RequestBody TagCreateRequest request) {
        Tag tag = tagService.create(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(TagResponse.from(tag));
    }

    @PostMapping("/get-or-create")
    public ResponseEntity<TagResponse> getOrCreateTag(@Valid @RequestBody TagCreateRequest request) {
        Tag tag = tagService.getOrCreate(request.name());
        return ResponseEntity.ok(TagResponse.from(tag));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<TagResponse>> getOrCreateTags(@RequestBody Set<String> names) {
        List<TagResponse> tags = tagService.getOrCreateAll(names).stream()
            .map(TagResponse::from)
            .toList();

        return ResponseEntity.ok(tags);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagResponse> updateTag(
        @PathVariable Long id,
        @Valid @RequestBody TagUpdateRequest request
    ) {
        Tag tag = tagService.updateName(id, request.name());
        return ResponseEntity.ok(TagResponse.from(tag));
    }

    @PatchMapping("/{id}/name")
    public ResponseEntity<TagResponse> updateTagName(
        @PathVariable Long id,
        @RequestParam String name
    ) {
        Tag tag = tagService.updateName(id, name);
        return ResponseEntity.ok(TagResponse.from(tag));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        tagService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-name/{name}")
    public ResponseEntity<Void> deleteTagByName(@PathVariable String name) {
        tagService.deleteByName(name);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countTags() {
        return ResponseEntity.ok(tagService.count());
    }
}
