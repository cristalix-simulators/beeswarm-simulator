package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;

public class BeeService {

    public void initializeBees(BeeSwarmPlayer simulatorPlayer) {
        for (HiveSlot slot : simulatorPlayer.getHiveSlots().values()) {
            Bee bee = slot.getBee();
            if (bee != null) {
                updateBee(simulatorPlayer, bee);
            }
        }
    }

    /**
     * Adds xp to one of the player's bees.
     *
     * @param simulatorPlayer the player owning the bee
     * @param bee             the bee receiving xp
     * @param xp              the xp to add
     */
    public void addBeeXp(BeeSwarmPlayer simulatorPlayer, Bee bee, BigNumber xp) {
        bee.setXp(bee.getXp().add(xp));
        updateBee(simulatorPlayer, bee);
    }

    public BigNumber getLevelXp(int level) {
        return BeeCalculator.levelXp(level);
    }

    /**
     * @return the level the bee would have with {@code xp}, without changing the bee
     */
    public int getLevel(BeeSwarmPlayer simulatorPlayer, BigNumber xp) {
        return BeeCalculator.level(simulatorPlayer, xp);
    }

    public void updateBee(BeeSwarmPlayer simulatorPlayer, Bee bee) {
        bee.setLevel(BeeCalculator.level(simulatorPlayer, bee));
    }

}
