package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.visual.worlddisplay.WorldDisplay;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * An ability a bee spawned, lying next to its owner until they collect it or it expires.
 */
@Getter
@AllArgsConstructor
public class AbilityToken {

    private final UUID id;
    private final UUID ownerId;
    private final int slotId;
    private final Bee bee;
    private final BeeAbility ability;
    private final WorldDisplay display;
    private final AbilityTokenZoneListener zoneListener;
    /**
     * The tick the token despawns at if nobody collected it.
     */
    private final int expireTick;

}
