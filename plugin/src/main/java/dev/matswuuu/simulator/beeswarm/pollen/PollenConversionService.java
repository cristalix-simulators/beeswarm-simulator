package dev.matswuuu.simulator.beeswarm.pollen;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.requirement.config.MakeHoneyRequirement;
import dev.matswuuu.simulator.beeswarm.stat.BeeSwarmStats;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;

import java.util.Map;

/**
 * Turns the pollen in a player's bag into honey, one bee's load at a time: a bee takes pollen from
 * the bag, and the honey is made once the bee has finished converting it.
 */
public class PollenConversionService {

    private static final String POLLEN_RESOURCE = "pollen";
    private static final String HONEY_RESOURCE = "honey";

    private final PollenService pollenService;
    private final RequirementService requirementService;

    public PollenConversionService(PollenService pollenService, RequirementService requirementService) {
        this.pollenService = pollenService;
        this.requirementService = requirementService;
    }

    public BigNumber getPollen(BeeSwarmPlayer simulatorPlayer) {
        return simulatorPlayer.requireResource(POLLEN_RESOURCE).getValue();
    }

    /**
     * A bee takes pollen out of the player's bag to convert it.
     *
     * <pre>
     * taken = min(amount, currentPollen)
     * </pre>
     *
     * {@code taken} is subtracted from the {@code pollen} resource. If the bag is empty
     * ({@code currentPollen <= 0}), nothing is taken.
     *
     * @param simulatorPlayer the player whose bag the pollen is taken from
     * @param amount          how much the bee takes at most, normally its conversion amount
     * @return the pollen taken, zero if none
     */
    public BigNumber takePollen(BeeSwarmPlayer simulatorPlayer, BigNumber amount) {
        BigNumber taken = amount.atMost(getPollen(simulatorPlayer));
        if (taken.lessThanOrEqual(BigNumber.ZERO)) {
            return BigNumber.ZERO;
        }

        simulatorPlayer.subtractResource(POLLEN_RESOURCE, taken);
        return taken;
    }

    /**
     * Turns pollen a bee took into honey, scaled by the player's conversion multiplier.
     *
     * <pre>
     * honey = pollen * conversionMultiplier
     * </pre>
     *
     * {@code honey} is credited to the {@code honey} resource and to {@link MakeHoneyRequirement}.
     *
     * @param simulatorPlayer the player the honey is credited to
     * @param pollen          the pollen the bee took, see {@link #takePollen}
     */
    public void makeHoney(BeeSwarmPlayer simulatorPlayer, BigNumber pollen) {
        addHoney(simulatorPlayer, getHoney(simulatorPlayer, pollen));
    }

    /**
     * The honey {@link #makeHoney} would make from the pollen, without making it.
     *
     * <pre>
     * honey = pollen * (1 + conversionMultiplier)
     * </pre>
     */
    public BigNumber getHoney(BeeSwarmPlayer simulatorPlayer, BigNumber pollen) {
        BigNumber conversionMultiplier = simulatorPlayer.getStatValue(BeeSwarmStats.CONVERSION_MULTIPLIER).add(1);
        return pollen.multiply(conversionMultiplier);
    }

    /**
     * Credits honey that is already converted, e.g. {@link #getHoney} with a bonus applied, to the
     * {@code honey} resource and to {@link MakeHoneyRequirement}.
     */
    public void addHoney(BeeSwarmPlayer simulatorPlayer, BigNumber honey) {
        simulatorPlayer.addResource(HONEY_RESOURCE, honey);
        if (honey.greaterThan(BigNumber.ZERO)) {
            requirementService.callListeners(
                    simulatorPlayer,
                    MakeHoneyRequirement.class,
                    new RequirementListener.Context(Map.of(
                            MakeHoneyRequirement.QUANTITY, honey
                    ))
            );
        }
    }

    /**
     * Puts pollen a bee took but never converted back into the player's bag.
     *
     * <pre>
     * free     = capacity * (1 + capacityMultiplier) - currentPollen
     * returned = min(pollen, free)
     * </pre>
     *
     * {@code returned} is credited to the {@code pollen} resource. The bag never exceeds its
     * capacity: pollen that no longer fits is discarded, as it is when harvesting.
     *
     * @param simulatorPlayer the player whose bag the pollen goes back into
     * @param pollen          the pollen the bee took, see {@link #takePollen}
     */
    public void returnPollen(BeeSwarmPlayer simulatorPlayer, BigNumber pollen) {
        BigNumber freeSpace = pollenService.getFreeSpace(simulatorPlayer);
        BigNumber returned = pollen.atMost(freeSpace);
        if (returned.greaterThan(BigNumber.ZERO)) {
            simulatorPlayer.addResource(POLLEN_RESOURCE, returned);
        }
    }

}
