package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityState;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One player's swarm: which bees follow them, in which order, and how each of them flies.
 */
public class BeeSwarm extends AbstractBeeSwarm {

    @Getter
    private final BeeSwarmPlayer owner;
    /**
     * key = slot id
     */
    private final Map<Integer, BeeAbilityState> abilityStates = new HashMap<>();
    /**
     * Whether the owner sees where the server puts each bee.
     */
    @Getter
    @Setter
    private boolean debug;

    public BeeSwarm(BeeSwarmPlayer owner, long seed) {
        super(seed);
        this.owner = owner;
    }

    /**
     * Rebuilds the roster from the owner's hive slots: every slot holding a bee, ordered by slot id.
     * The flights and ability states of bees that left the swarm are dropped.
     *
     * @return whether the roster changed
     */
    public boolean refresh() {
        List<SwarmBeeData> current = owner.getHiveSlots().entrySet().stream()
                .filter(entry -> entry.getValue().getBee() != null)
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> toData(entry.getKey(), entry.getValue().getBee()))
                .toList();
        if (!setBees(current)) return false;

        abilityStates.keySet().retainAll(getSlotIds());
        return true;
    }

    private SwarmBeeData toData(int slotId, Bee bee) {
        ModelDisplay model = bee.getModelDisplay();
        return new SwarmBeeData(
                slotId,
                getBeeSeed(slotId),
                model != null && model.isValid() ? model : null,
                bee.getGatherAnimation(),
                bee.getConversionAnimation(),
                bee.getAttackAnimation()
        );
    }

    /**
     * @return the ability cooldowns of the bee in the slot, created empty on first use
     */
    public BeeAbilityState getAbilityState(int slotId) {
        return abilityStates.computeIfAbsent(slotId, _ -> new BeeAbilityState());
    }

}
