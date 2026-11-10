package dev.matswuuu.simulator.beeswarm.gumdrop;

import java.time.Duration;
import java.util.List;

/**
 * A batch of gumdrops that fall on random flowers around a player and cover a goo blob where each one
 * lands, as dropped by a {@link Gumdrop} item or a gumdrop barrage ability.
 */
public interface GumdropDrop {

    /**
     * @return how many gumdrops fall
     */
    int getCount();

    /**
     * @return the largest horizontal distance, in blocks, from the player to the flower a gumdrop lands on
     */
    double getSpreadRadius();

    /**
     * @return the largest distance, in blocks, from a landing flower to a flower its goo blob covers
     */
    double getBlobRadius();

    /**
     * @return how long the goo stays on a covered flower
     */
    Duration getGooDuration();

    /**
     * @return the height, in blocks, a gumdrop falls from
     */
    double getFallHeight();

    /**
     * @return how long a gumdrop falls
     */
    Duration getFallTime();

    /**
     * @return the time between two gumdrops
     */
    Duration getDropInterval();

    /**
     * @return names of the Wada particle textures of a falling gumdrop, one picked at random per gumdrop
     */
    List<String> getTextures();

    /**
     * @return the size of a falling gumdrop
     */
    double getSize();

    /**
     * @return name of the Wada particle preset played where a gumdrop lands
     */
    String getSplashParticle();

}
