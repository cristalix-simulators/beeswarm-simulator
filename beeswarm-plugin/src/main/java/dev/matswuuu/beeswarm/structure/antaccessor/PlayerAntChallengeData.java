package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.lawnmower.Lawnmower;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PlayerAntChallengeData {

    final long startTime = System.currentTimeMillis();
    final long endTime;

    // Each round with its start time
    List<Long> rounds = new ArrayList<>();
    Collection<EnemyMob> ants = new HashSet<>();
    int score;
    long collected;
    long required;
    Lawnmower lawnmower;

    public PlayerAntChallengeData(long duration, long required) {
         this.endTime = startTime + duration;
         startRound(required);
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= endTime;
    }

    public boolean startRound(long required) {
        var currentRound = getRound();
        var index = currentRound - 2;
        if (index >= 0) {
            var time = rounds.get(index);
            if (time > System.currentTimeMillis() - 3_000) return false;
        }

        this.collected = 0;
        this.required = required;
        rounds.add(System.currentTimeMillis());
        return true;
    }

    public int getRound() {
        return rounds.size();
    }

}
