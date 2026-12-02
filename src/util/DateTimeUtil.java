package util;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateTimeUtil {

    public static final DateTimeFormatter DATE_FORMATTER
            = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH);

    public static final DateTimeFormatter TIME_FORMATTER
            = DateTimeFormatter.ofPattern("HH:mm");

    public static final DateTimeFormatter DATE_TIME_FORMATTER
            = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm", Locale.ENGLISH);
    public static final DateTimeFormatter TIME_DATE_FORMATTER
            = DateTimeFormatter.ofPattern("HH:mm, dd/MM/yyyy", Locale.ENGLISH);

}
