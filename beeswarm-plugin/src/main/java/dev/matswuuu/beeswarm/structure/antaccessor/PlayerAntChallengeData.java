package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.ant.lawnmower.Lawnmower;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PlayerAntChallengeData {

    final long timeStarted = System.currentTimeMillis();
    final long timeEnd = timeStarted + Duration.ofMinutes(5).toMillis();

    int round = 1;
    int score;
    long collected;
    long required = 2_000;
    Set<EnemyMob> ants = new HashSet<>();
    Lawnmower lawnmower;

    public boolean isEnded() {
        return System.currentTimeMillis() >= timeEnd;
    }

}
