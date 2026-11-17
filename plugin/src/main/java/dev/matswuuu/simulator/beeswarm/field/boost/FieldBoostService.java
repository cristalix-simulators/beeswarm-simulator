package dev.matswuuu.simulator.beeswarm.field.boost;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.visual.VisualObjectService;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Shows the fields a player boosted with a boost item (glitter, dice) as {@link FieldBoostModel}s,
 * seen by that player only, for as long as the boost lasts.
 *
 * <p>A boost is known by name per player, the name of its buff: showing a boost again replaces all
 * the fields shown for it, so a new use moves the glitter to the new fields and restarts its time.
 * Boosts end on their own when they expire, and when their player leaves.
 *
 * <p>The models are world visual objects, so the core decides when the client draws them: only
 * while the player has the field's chunk loaded in the field's world.
 */
public class FieldBoostService {

    public static final long TICKS_INTERVAL = 20;

    private final VisualObjectService visualObjectService;
    /**
     * key = player id, then boost name.
     */
    private final Map<UUID, Map<String, Boost>> boosts = new HashMap<>();

    public FieldBoostService(VisualObjectService visualObjectService) {
        this.visualObjectService = visualObjectService;
    }

    /**
     * Shows the fields to the player for the duration, replacing the fields of the boost of the same
     * name.
     */
    public void show(BeeSwarmPlayer simulatorPlayer, String name, Collection<Field> fields, Duration duration) {
        List<FieldBoostModel> models = fields.stream()
                .map(field -> {
                    FieldBoostModel model = new FieldBoostModel(field.getZone());
                    model.getWhoCanView().add(simulatorPlayer.getId());
                    return model;
                })
                .toList();

        Map<String, Boost> playerBoosts = boosts.computeIfAbsent(simulatorPlayer.getId(), _ -> new HashMap<>());
        Boost previous = playerBoosts.put(name, new Boost(
                simulatorPlayer, models, System.currentTimeMillis() + duration.toMillis()));
        if (previous != null) {
            visualObjectService.removeVisualObjects(previous.models);
        }
        visualObjectService.addVisualObjects(models);
    }

    /**
     * Ends the boosts that expired or whose player left.
     */
    public void tick() {
        long now = System.currentTimeMillis();
        Iterator<Map<String, Boost>> players = boosts.values().iterator();
        while (players.hasNext()) {
            Map<String, Boost> playerBoosts = players.next();
            playerBoosts.values().removeIf(boost -> {
                if (boost.expireTime > now && boost.isOwnerOnline()) return false;
                visualObjectService.removeVisualObjects(boost.models);
                return true;
            });
            if (playerBoosts.isEmpty()) {
                players.remove();
            }
        }
    }

    private record Boost(BeeSwarmPlayer simulatorPlayer, List<FieldBoostModel> models, long expireTime) {

        private boolean isOwnerOnline() {
            Player player = simulatorPlayer.getPlayer();
            return player != null && player.isOnline();
        }

    }

}
