package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.visual.worlddisplay.WorldDisplay;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Location;

import java.util.UUID;

/**
 * An ability a bee spawned, lying next to its owner until they collect it or it expires.
 */
@Getter
@AllArgsConstructor
public class AbilityToken<T extends BeeAbility> {

    private final UUID id;
    private final UUID ownerId;
    private final int slotId;
    private final Bee bee;
    private final T ability;
    /**
     * The point on the ground the token lies at.
     */
    private final Location location;
    private final WorldDisplay display;
    private final AbilityTokenZoneListener zoneListener;
    /**
     * The tick the token despawns at if nobody collected it.
     */
    private final int expireTick;

}
