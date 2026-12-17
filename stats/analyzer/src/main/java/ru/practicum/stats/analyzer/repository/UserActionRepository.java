package ru.practicum.stats.analyzer.repository;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.stats.analyzer.model.UserAction;

import java.util.List;
import java.util.Optional;

public interface UserActionRepository extends JpaRepository<UserAction, Long> {

    Optional<UserAction> findByUserAndEvent(Long user, Long event);

    List<UserAction> findAllByUser(Long user);

    @Query("select u.event from UserAction u where u.user = :user")
    List<Long> findAllViewed(@Param("user") Long user);

    @Query("select u.event from UserAction u where u.user = :user order by u.timestamp desc")
    List<Long> findRecentlyViewed(@Param("user") Long user, Limit limit);

    List<UserAction> findAllByEventIn(List<Long> events);

}
