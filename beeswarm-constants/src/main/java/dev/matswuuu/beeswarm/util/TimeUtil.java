package dev.matswuuu.beeswarm.util;

import lombok.experimental.UtilityClass;

import java.time.Clock;
import java.time.Instant;

@UtilityClass
public class TimeUtil {

    public Instant instant() {
        return Instant.now(Clock.systemUTC());
    }

    public long now() {
        return instant().toEpochMilli();
    }

    public long _3sec() {
        return instant().getEpochSecond() / 3;
    }

}
