package dev.matswuuu.beeswarm.structure.antaccessor;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PlayerAntChallengeData {

    final long timeStarted = System.currentTimeMillis();
    final long timeEnd = timeStarted + Duration.ofMinutes(5).toMillis();

    int round = 1;
    int score;
    long collected;
    long required = 2_000;
    boolean lawnmowerAlive;

    public boolean isEnded() {
        return System.currentTimeMillis() >= timeEnd;
    }

}
