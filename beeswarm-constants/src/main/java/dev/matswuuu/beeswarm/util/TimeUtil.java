package dev.matswuuu.beeswarm.util;

import lombok.experimental.UtilityClass;

import java.time.Instant;

@UtilityClass
public class TimeUtil {

    public static long currentTimeMillis = -1;

    public long millis() {
        return currentTimeMillis == -1 ?
                Instant.now().toEpochMilli() : currentTimeMillis;
    }

    public long seconds() {
        return millis() / 1_000;
    }

    public long _3sec() {
        return seconds() / 3;
    }

}
