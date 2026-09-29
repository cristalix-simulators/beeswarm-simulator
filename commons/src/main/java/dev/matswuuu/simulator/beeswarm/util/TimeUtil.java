package dev.matswuuu.simulator.beeswarm.util;

import lombok.experimental.UtilityClass;
import lombok.val;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.TimeZone;

@UtilityClass
public class TimeUtil {

    /**
     * Test seam: at {@code -1} the wall clock is used, any other value is
     * returned verbatim by {@link #millis()}. Written only from the main thread
     * or from a test, hence {@code volatile} — this project runs a
     * virtual-thread executor, and a plain {@code long} write gives neither
     * visibility nor atomicity across threads.
     */
    public static volatile long currentTimeMillis = -1;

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

    public String getMoscowTime(long time) {
        val zone = ZoneId.of("Europe/Moscow");
        val instant = Instant.ofEpochMilli(time).atZone(zone);
        val date = Date.from(instant.toInstant());

        val formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        formatter.setTimeZone(TimeZone.getTimeZone(zone));
        return formatter.format(date);
    }

}
