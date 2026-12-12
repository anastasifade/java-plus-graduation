package ru.practicum.events.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class DomainConstants {

    public final int MAX_TITLE = 50;

    public final int MIN_EVENT_TITLE = 3;
    public final int MAX_EVENT_TITLE = 120;

    public final int MIN_ANNOTATION = 20;
    public final int MAX_ANNOTATION = 2000;

    public final int MIN_DESCRIPTION = 20;
    public final int MAX_DESCRIPTION = 7000;

    public final int OWNER_MIN_HOURS_BEFORE_START = 2;
    public final int ADMIN_MIN_HOURS_BEFORE_START = 1;
}
