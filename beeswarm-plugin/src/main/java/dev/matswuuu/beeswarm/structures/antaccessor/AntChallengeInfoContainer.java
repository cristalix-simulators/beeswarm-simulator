package dev.matswuuu.beeswarm.structures.antaccessor;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class AntChallengeInfoContainer {

    final long timeStarted = System.currentTimeMillis();
    final long timeEnd = timeStarted + 1000 * 60 * 5;

    int round = 1;
    int score;
    long collected;
    long required = 2_000;
    boolean lawnmowerAlive;

    public boolean isEnded() {
        return System.currentTimeMillis() >= timeEnd;
    }

}
