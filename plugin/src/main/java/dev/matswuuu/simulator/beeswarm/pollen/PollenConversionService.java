package dev.matswuuu.simulator.beeswarm.pollen;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeSwarmStats;
import dev.matswuuu.simulator.number.BigNumber;

public class PollenConversionService {

    private static final String POLLEN_RESOURCE = "pollen";
    private static final String HONEY_RESOURCE = "honey";

    /**
     * Converts pollen into honey: the bee takes up to its conversion amount of pollen from the
     * player's bag and turns it into honey, scaled by the player's conversion multiplier.
     *
     * <pre>
     * taken = min(convertionAmount, currentPollen)
     * honey = taken * conversionMultiplier
     * </pre>
     *
     * {@code taken} is subtracted from the {@code pollen} resource and {@code honey} is credited
     * to the {@code honey} resource. When the bag holds at least {@code convertionAmount}, this
     * is exactly {@code honey = convertionAmount * conversionMultiplier}; when it holds less, the
     * bee converts only what is left. If the bag is empty ({@code currentPollen <= 0}), nothing
     * happens.
     *
     * @param simulatorPlayer the player whose pollen is converted
     * @param bee             the converting bee
     */
    public void convertPollen(BeeSwarmPlayer simulatorPlayer, Bee bee) {
        BigNumber currentPollen = simulatorPlayer.requireResource(POLLEN_RESOURCE).getValue();
        if (currentPollen.lessThanOrEqual(BigNumber.ZERO)) {
            return;
        }

        BigNumber taken = bee.getConvertionAmount().atMost(currentPollen);
        BigNumber honey = taken.multiply(simulatorPlayer.getStatValue(BeeSwarmStats.CONVERSION_MULTIPLIER));

        simulatorPlayer.subtractResource(POLLEN_RESOURCE, taken);
        simulatorPlayer.addResource(HONEY_RESOURCE, honey);
    }

}
