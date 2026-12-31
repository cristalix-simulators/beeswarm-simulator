package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * Hears of every mob the player's bees kill, see {@link MobService#registerKillListener}.
 */
public interface MobKillListener {

    /**
     * Runs once the mob is despawned and its rewards are given.
     *
     * @param summoned whether the mob was {@link MobService#summon summoned} for the player, in which
     *                 case it is gone for good rather than respawning
     */
    void onKill(BeeSwarmPlayer simulatorPlayer, Mob mob, boolean summoned);

}
