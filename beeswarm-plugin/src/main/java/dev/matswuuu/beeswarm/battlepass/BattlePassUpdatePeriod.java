package dev.matswuuu.beeswarm.battlepass;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.Arrays;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum BattlePassUpdatePeriod {
    HOURLY(Duration.ofMinutes(2)),
    DAILY(Duration.ofDays(1)),
    SEASONAL(Duration.ofSeconds(-1));

    Duration time;

    public String localizedName() {
        return I18NPattern.BATTLE_PASS_PERIOD.formatted(name());
    }

}
