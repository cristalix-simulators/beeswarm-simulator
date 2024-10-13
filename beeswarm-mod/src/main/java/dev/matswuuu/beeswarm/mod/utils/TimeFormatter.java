package dev.matswuuu.beeswarm.mod.utils;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.i18n.I18n;

import java.time.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Accessors(fluent = true, chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class TimeFormatter {

    final Set<TimeField> fields = new HashSet<>();
    final long milliseconds;

    String yearI18n = I18N.BEESWARM_UTIL_TIME_YEAR;
    String monthI18n = I18N.BEESWARM_UTIL_TIME_MONTH;
    String weekI18n = I18N.BEESWARM_UTIL_TIME_WEEK;
    String dayI18n = I18N.BEESWARM_UTIL_TIME_DAY;
    String hourI18n = I18N.BEESWARM_UTIL_TIME_HOUR;
    String minuteI18n = I18N.BEESWARM_UTIL_TIME_MINUTE;
    String secondI18n = I18N.BEESWARM_UTIL_TIME_SECOND;

    boolean applyIfZero;

    public static TimeFormatter of(TimeUnit timeUnit, long time) {
        return new TimeFormatter(timeUnit.toMillis(time));
    }

    public static TimeFormatter ofMilliseconds(long milliseconds) {
        return of(TimeUnit.MILLISECONDS, milliseconds);
    }

    public TimeFormatter with(Collection<TimeField> timeFields) {
        fields.addAll(timeFields);
        return this;
    }

    public TimeFormatter with(TimeField... timeFields) {
        return with(CollectionUtils.setOf(timeFields));
    }

    public String get(String beforeTime) {
        val args = new ArrayList<>();
        args.add(beforeTime);

        val startDateTime = LocalDateTime.ofInstant(Instant.EPOCH, ZoneId.systemDefault());
        val endInstant = Instant.ofEpochMilli(milliseconds);
        val endDateTime = LocalDateTime.ofInstant(endInstant, ZoneId.systemDefault());
        val period = Period.between(startDateTime.toLocalDate(), endDateTime.toLocalDate());
        val duration = Duration.between(startDateTime.toLocalTime(), endDateTime.toLocalTime());

        if (fields.contains(TimeField.YEAR)) {
            val years = period.getYears();
            if (years > 0 || applyIfZero) args.add(I18n.of(yearI18n, years));
        }
        if (fields.contains(TimeField.MONTH)) {
            val months = period.getMonths();
            if (months > 0 || applyIfZero) args.add(I18n.of(monthI18n, months));
        }
        if (fields.contains(TimeField.WEEK)) {
            val weeks = period.getDays() / 7;
            if (weeks > 0 || applyIfZero) args.add(I18n.of(weekI18n, weeks));
        }
        if (fields.contains(TimeField.DAY)) {
            val days = period.getDays() % 7;
            if (days > 0 || applyIfZero) args.add(I18n.of(dayI18n, days));
        }
        if (fields.contains(TimeField.HOUR)) {
            val hours = duration.toHours() % 24;
            if (hours > 0 || applyIfZero) args.add(I18n.of(hourI18n, hours));
        }
        if (fields.contains(TimeField.MINUTE)) {
            val minutes = duration.toMinutes() % 60;
            if (minutes > 0 || applyIfZero) args.add(I18n.of(minuteI18n, minutes));
        }
        if (fields.contains(TimeField.SECOND)) {
            val seconds = duration.getSeconds() % 60;
            if (seconds > 0 || applyIfZero) args.add(I18n.of(secondI18n, seconds));
        }

        return I18n.of(I18N.BEESWARM_UTIL_TIME_TIME_LEFT, args.toArray());
    }

    public String get() {
        return get("");
    }

    public enum TimeField {
        YEAR,
        MONTH,
        WEEK,
        DAY,
        HOUR,
        MINUTE,
        SECOND
    }

}
