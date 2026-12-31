package dev.matswuuu.simulator.beeswarm.sprout;

import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.number.BigNumber;
import gg.cristalix.wada.component.reactiveprogress.data.type.WorldReactiveProgress;
import lombok.Data;
import org.bukkit.Location;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Data
public class Sprout {

    private final UUID id = UUID.randomUUID();
    /** Name of the {@link dev.matswuuu.simulator.beeswarm.sprout.config.SproutDefinition} the sprout was generated from. */
    private String name;
    /** Locations of the blocks pasted for the sprout's structure. */
    private Set<Location> blocks = new HashSet<>();
    /** Rewards rolled when the sprout is destroyed. */
    private Set<SproutReward> rewards = new HashSet<>();
    /** Remaining health of the sprout. */
    private BigNumber health;
    /** Initial health of the sprout, used as the maximum of its health bar. */
    private BigNumber maxHealth;
    /** The world reactive progress bar spawned with this sprout, showing its health. */
    private WorldReactiveProgress healthBar;
    /** Epoch millis at which the sprout is removed. */
    private long removeTimeMillis;
    /** Id of the player who planted the sprout, or {@code null} when nobody did. */
    private UUID summonerId;
    /** Total damage dealt to the sprout, keyed by the id of the player who dealt it. */
    private Map<UUID, BigNumber> damageByPlayer = new HashMap<>();
    /** The scoreboard of the top damage dealers, shown to the players on the sprout's field. */
    private SproutDamageScoreboard damageScoreboard;
    /** Tracks the players on the sprout's field. */
    private SproutZoneListener zoneListener;

    /**
     * The damage dealers with the most damage dealt, highest first, at most {@code limit} of them.
     */
    public List<Map.Entry<UUID, BigNumber>> getTopDamagers(int limit) {
        return damageByPlayer.entrySet().stream()
                .sorted(Map.Entry.<UUID, BigNumber>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> Map.entry(entry.getKey(), entry.getValue()))
                .toList();
    }

}
