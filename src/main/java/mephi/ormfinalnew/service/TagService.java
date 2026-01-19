package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Tag;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TagService {
    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public Tag findById(Long id) {
        return tagRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Tag", id));
    }

    public Optional<Tag> findByName(String name) {
        return tagRepository.findByName(name);
    }

    public Tag getByName(String name) {
        return tagRepository.findByName(name)
            .orElseThrow(() -> new EntityNotFoundException("Tag with name: " + name));
    }

    public List<Tag> findAll() {
        return tagRepository.findAll();
    }

    public List<Tag> findByNames(Set<String> names) {
        return tagRepository.findByNameIn(names);
    }

    public List<Tag> findByCourseId(Long courseId) {
        return tagRepository.findByCourseId(courseId);
    }

    @Transactional
    public Tag create(String name) {
        if (tagRepository.findByName(name).isPresent()) {
            throw new DuplicateEntityException("Tag", "name", name);
        }

        Tag tag = Tag.builder()
            .name(name)
            .build();

        return tagRepository.save(tag);
    }

    @Transactional
    public Tag save(Tag tag) {
        if (tag.getId() == null) {
            if (tagRepository.findByName(tag.getName()).isPresent()) {
                throw new DuplicateEntityException("Tag", "name", tag.getName());
            }
        }

        return tagRepository.save(tag);
    }

    @Transactional
    public Tag getOrCreate(String name) {
        return tagRepository.findByName(name)
            .orElseGet(() -> {
                Tag tag = Tag.builder().name(name).build();

                return tagRepository.save(tag);
            });
    }

    @Transactional
    public List<Tag> getOrCreateAll(Collection<String> names) {
        return names.stream()
            .map(this::getOrCreate)
            .collect(Collectors.toList());
    }

    @Transactional
    public Tag updateName(Long tagId, String newName) {
        Tag tag = findById(tagId);

        if (!tag.getName().equals(newName) && tagRepository.findByName(newName).isPresent()) {
            throw new DuplicateEntityException("Tag", "name", newName);
        }

        tag.setName(newName);

        return tagRepository.save(tag);
    }

    @Transactional
    public void delete(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new EntityNotFoundException("Tag", id);
        }

        tagRepository.deleteById(id);
    }

    @Transactional
    public void deleteByName(String name) {
        Tag tag = getByName(name);
        tagRepository.delete(tag);
    }

    public long count() {
        return tagRepository.count();
    }

    public boolean hasName(String name) {
        return tagRepository.findByName(name).isPresent();
    }

    public Set<String> getAllTagNames() {
        return tagRepository.findAll().stream()
            .map(Tag::getName)
            .collect(Collectors.toSet());
    }
}
