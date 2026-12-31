package dev.matswuuu.simulator.beeswarm.treat;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.BeeService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.requirement.config.FeedBeeRequirement;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;

import java.util.Map;

public class TreatService {

    private final BeeSwarmPlayerService playerService;
    private final BeeService beeService;
    private final RequirementService requirementService;

    public TreatService(BeeSwarmPlayerService playerService,
                        BeeService beeService,
                        RequirementService requirementService) {
        this.playerService = playerService;
        this.beeService = beeService;
        this.requirementService = requirementService;
    }

    /**
     * Feeds treats from the player's inventory to one of the player's bees.
     *
     * <pre>
     * fed = floor(treatQuantity)
     * bee.xp += treat.xp * fed
     * </pre>
     *
     * {@code fed} treats are taken from the inventory stack and credited to
     * {@link FeedBeeRequirement}. Nothing changes and {@code false} is
     * returned when {@code fed} is not positive, the bee is not in one of the player's hive slots,
     * the treat is not in the player's inventory, or the stack holds fewer than {@code fed} treats.
     *
     * @param simulatorPlayer the player feeding the bee
     * @param bee             the bee being fed
     * @param treat           the treat stack from the player's inventory
     * @param treatQuantity   how many treats to feed
     * @return whether the bee was fed
     */
    public boolean feedBee(BeeSwarmPlayer simulatorPlayer,
                           Bee bee,
                           Treat treat,
                           BigNumber treatQuantity) {
        BigNumber fed = treatQuantity.floor();
        if (fed.lessThanOrEqual(BigNumber.ZERO)) {
            return false;
        }
        if (treat.getQuantity().lessThan(fed)) {
            return false;
        }

        playerService.takeItem(simulatorPlayer, treat, fed);
        beeService.addBeeXp(simulatorPlayer, bee, getFeedXp(treat, fed));
        requirementService.callListeners(
                simulatorPlayer,
                FeedBeeRequirement.class,
                new RequirementListener.Context(Map.of(
                        FeedBeeRequirement.QUANTITY, fed,
                        FeedBeeRequirement.TREAT_NAME, treat.getName()
                ))
        );
        return true;
    }

    /**
     * @return the xp {@link #feedBee} grants for {@code treatQuantity} treats: {@code treat.xp * floor(treatQuantity)}
     */
    public BigNumber getFeedXp(Treat treat, BigNumber treatQuantity) {
        return treat.getXp().multiply(treatQuantity.floor());
    }

}
