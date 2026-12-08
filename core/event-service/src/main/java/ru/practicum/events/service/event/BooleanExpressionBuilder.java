package ru.practicum.events.service.event;

import com.querydsl.core.BooleanBuilder;
import org.springframework.stereotype.Component;
import ru.practicum.common.dto.event.EventState;
import ru.practicum.common.dto.event.SubscriptionEventSearchParams;
import ru.practicum.events.dto.event.EventAdminSearchParams;
import ru.practicum.events.dto.event.EventSearchParams;
import ru.practicum.events.model.QEvent;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class BooleanExpressionBuilder {

    public BooleanBuilder build(EventSearchParams params) {
        BooleanBuilder exp = new BooleanBuilder()
                .and(QEvent.event.state.eq(EventState.PUBLISHED));
        addTextFilter(exp, params.text());
        addCategoryFilter(exp, params.categories());
        addPaidFilter(exp, params.paid());
        addDateRangeFilter(exp, params.rangeStart(), params.rangeEnd());

        return exp;
    }

    public BooleanBuilder build(EventAdminSearchParams params) {
        BooleanBuilder exp = new BooleanBuilder();
        addInitiatorFilter(exp, params.userIds());
        addCategoryFilter(exp, params.categoryIds());
        addDateRangeAdminFilter(exp, params.start(), params.end());

        return exp;
    }

    public BooleanBuilder build(SubscriptionEventSearchParams params) {
        BooleanBuilder exp = new BooleanBuilder()
                .and(QEvent.event.initiator.initiatorId.in(params.authorIds()));
        addDateRangeFilter(exp, params.start(), params.end());

        return exp;
    }

    private void addTextFilter(BooleanBuilder exp, String text) {
        if (text == null || text.isBlank()) return;
        exp.andAnyOf(QEvent.event.annotation.toLowerCase().contains(text.toLowerCase()),
                QEvent.event.description.toLowerCase().contains(text));
    }

    private void addCategoryFilter(BooleanBuilder exp, List<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) return;
        exp.and(QEvent.event.category.id.in(categoryIds));
    }

    private void addPaidFilter(BooleanBuilder exp, Boolean paid) {
        if (paid == null) return;
        exp.and(QEvent.event.paid.eq(paid));
    }

    private void addDateRangeFilter(BooleanBuilder exp, LocalDateTime start, LocalDateTime end) {
        if (start == null && end == null) {
            start = LocalDateTime.now();
        }
        exp.and(QEvent.event.eventDate.after(start));

        if (end != null) {
            exp.and(QEvent.event.eventDate.before(end));
        }
    }

    private void addDateRangeAdminFilter(BooleanBuilder exp, LocalDateTime start, LocalDateTime end) {
        if (start != null) {
            exp.and(QEvent.event.eventDate.after(start));
        }

        if (end != null) {
            exp.and(QEvent.event.eventDate.before(end));
        }
    }

    private void addInitiatorFilter(BooleanBuilder exp, List<Long> initiatorIds) {
        if (initiatorIds == null || initiatorIds.isEmpty()) return;
        exp.and(QEvent.event.initiator.initiatorId.in(initiatorIds));
    }
}
