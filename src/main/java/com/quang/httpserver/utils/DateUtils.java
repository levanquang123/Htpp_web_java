package com.quang.httpserver.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateUtils {

    private static final SimpleDateFormat httpDateFormat =
            new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);

    static {
        httpDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
    }

    public static String formatHttpDate(long millis) {
        return httpDateFormat.format(new Date(millis));
    }

    public static long parseHttpDate(String httpDate) {
        try {
            return httpDateFormat.parse(httpDate).getTime();
        } catch (Exception e) {
            return -1; // không parse được
        }
    }
}
