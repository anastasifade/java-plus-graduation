package ru.practicum.events.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.events.model.Category;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    @Query(value = "SELECT * FROM categories ORDER BY id ASC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<Category> findAll(@Param("offset") int offset, @Param("limit") int limit);

}