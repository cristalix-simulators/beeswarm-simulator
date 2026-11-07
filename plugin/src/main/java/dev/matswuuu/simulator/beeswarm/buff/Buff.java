package dev.matswuuu.simulator.beeswarm.buff;

import dev.matswuuu.simulator.stat.Stat;

import java.util.List;

/**
 * An active timed buff of a player.
 *
 * @param expireTime the epoch millis the buff ends at
 * @param stats      the stats of all stacks together
 */
public record Buff(int stacks, long expireTime, List<Stat> stats) {

    public boolean isExpired(long now) {
        return expireTime <= now;
    }

}
