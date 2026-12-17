package ru.practicum.users.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class DtoConstants {
    public final int MIN_USERNAME = 2;
    public final int MAX_USERNAME = 250;

    public final int MIN_EMAIL = 6;
    public final int MAX_EMAIL = 254;
}
