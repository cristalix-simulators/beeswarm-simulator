package dev.matswuuu.beeswarm.battlepass;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum BattlePassUpdatePeriod {
    HOURLY(Duration.ofHours(1), ChronoUnit.HOURS),
    DAILY(Duration.ofDays(1), ChronoUnit.DAYS),
    SEASONAL(Duration.ofSeconds(-1), null);

    Duration time;
    ChronoUnit truncateTime;


    public String localizedName() {
        return I18NPattern.BATTLE_PASS_PERIOD.formatted(name());
    }

    public long getNextUpdateTime() {
        if (truncateTime == null) {
            return 0;
        }

        var zone = ZoneId.of("Europe/Moscow");
        var zonedDateTime = ZonedDateTime.now(zone);
        var truncated = zonedDateTime.truncatedTo(truncateTime);
        var roundedUp = zonedDateTime.equals(truncated) ?
                zonedDateTime : truncated.plusSeconds(time.getSeconds());
        return roundedUp.toInstant().toEpochMilli();
    }

}
