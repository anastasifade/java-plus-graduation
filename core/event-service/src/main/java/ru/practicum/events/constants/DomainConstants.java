package ru.practicum.events.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class DomainConstants {

    public static final int MAX_TITLE = 50;

    public static final int MIN_EVENT_TITLE = 3;
    public static final int MAX_EVENT_TITLE = 120;

    public static final int MIN_ANNOTATION = 20;
    public static final int MAX_ANNOTATION = 2000;

    public static final int MIN_DESCRIPTION = 20;
    public static final int MAX_DESCRIPTION = 7000;

    public static final int OWNER_MIN_HOURS_BEFORE_START = 2;
    public static final int ADMIN_MIN_HOURS_BEFORE_START = 1;
}
