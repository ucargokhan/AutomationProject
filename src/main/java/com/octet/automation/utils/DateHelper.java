package com.octet.automation.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateHelper {

    private DateHelper() {}

    private static final DateTimeFormatter TR_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static String tomorrow() {
        return LocalDate.now().plusDays(1).format(TR_FORMAT);
    }

    public static String today() {
        return LocalDate.now().format(TR_FORMAT);
    }

    public static String format(LocalDate date, String pattern) {
        return date.format(DateTimeFormatter.ofPattern(pattern));
    }
}
