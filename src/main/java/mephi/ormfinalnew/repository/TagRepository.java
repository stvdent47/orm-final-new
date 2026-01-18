package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findByName(String name);

    boolean existsByName(String name);

    List<Tag> findByNameIn(Set<String> names);

    @Query("SELECT t FROM Tag t LEFT JOIN FETCH t.courses WHERE t.id = :id")
    Optional<Tag> findByIdWithCourses(@Param("id") Long id);

    @Query("SELECT DISTINCT t FROM Tag t JOIN t.courses c WHERE c.id = :courseId")
    List<Tag> findByCourseId(@Param("courseId") Long courseId);
}
