package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.lawnmower.Lawnmower;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.HashSet;
import java.util.Set;

@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PlayerAntChallengeData {

    final long startTime = System.currentTimeMillis();
    final long endTime;

    int round = 1;
    int score;
    long collected;
    long required;
    Set<EnemyMob> ants = new HashSet<>();
    Lawnmower lawnmower;

    public PlayerAntChallengeData(long duration, long required) {
         this.endTime = startTime + duration;
         this.required = required;
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= endTime;
    }

}
