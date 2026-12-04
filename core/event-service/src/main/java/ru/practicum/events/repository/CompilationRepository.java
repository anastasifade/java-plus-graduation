package ru.practicum.events.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.events.model.Compilation;

import java.util.List;
import java.util.Optional;

public interface CompilationRepository extends JpaRepository<Compilation, Long> {

    @Query(value = """
            SELECT id
            FROM compilations
            WHERE (:pinned IS NULL OR pinned = :pinned)
            ORDER BY id ASC
            LIMIT :limit
            OFFSET :offset
            """, nativeQuery = true)
    List<Long> findIdsForPageByPinned(@Param("pinned") Boolean pinned,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    @Query(value = """
            SELECT id
            FROM compilations
            ORDER BY id ASC
            LIMIT :limit
            OFFSET :offset
            """, nativeQuery = true)
    List<Long> findIdsForPage(@Param("offset") int offset, @Param("limit") int limit);

    @Query("""
            select distinct c from Compilation c
            left join fetch c.events e
            left join fetch e.category
            where c.id in :ids
            """)
    List<Compilation> findByIds(@Param("ids") List<Long> ids);

    @Query("""
            select distinct c from Compilation c
            left join fetch c.events e
            left join fetch e.category
            where c.id = :id
            """)
    Optional<Compilation> findById(@Param("id") Long id);

}
