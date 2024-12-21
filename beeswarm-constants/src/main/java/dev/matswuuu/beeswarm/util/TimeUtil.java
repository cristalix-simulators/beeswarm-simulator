package dev.matswuuu.beeswarm.util;

import lombok.experimental.UtilityClass;

import java.time.Clock;
import java.time.Instant;

@UtilityClass
public class TimeUtil {

    public long now() {
        return Instant.now(Clock.systemUTC()).toEpochMilli();
    }

}
