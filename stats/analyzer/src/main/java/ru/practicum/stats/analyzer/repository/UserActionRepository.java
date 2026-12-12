package ru.practicum.stats.analyzer.repository;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.stats.analyzer.model.UserAction;

import java.util.List;
import java.util.Optional;

public interface UserActionRepository extends JpaRepository<UserAction, Long> {

    Optional<UserAction> findByUserAndEvent(Long user, Long event);

    List<UserAction> findAllByUser(Long user);

    List<UserAction> findAllByUserOrderByTimestampDesc(Long user, Limit limit);

    List<UserAction> findAllByEventIn(List<Long> events);

}
