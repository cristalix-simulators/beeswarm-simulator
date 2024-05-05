package org.matswuuu.structures.antaccessor;

import lombok.*;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class AntChallengeInfoContainer {

    final long timeStarted = System.currentTimeMillis();

    int round = 1;
    int score;
    long collected;
    long required = 2_000;
    boolean lawnmowerAlive;

}
