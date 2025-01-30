package dev.matswuuu.beeswarm.item.shopitem.sprinkler.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.sprinkler.GamePlayerPlaceSprinklerEvent;
import dev.matswuuu.beeswarm.item.shopitem.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerPlaceSprinklerConstructionDistanceEventListener {

    private boolean isTooClose(Sprinkler sprinkler, Location sprinklerLocation) {
        var world = sprinklerLocation.getWorld();
        return sprinkler.getConstructions().stream()
                .anyMatch(v -> {
                    var location = v.getLocation();
                    return location.getWorld().equals(world) &&
                            location.distanceSquared(sprinklerLocation) < 49;
                });
    }

    @GenericEventHandler
    public void onEvent(GamePlayerPlaceSprinklerEvent event) {
        var user = event.getGamePlayer();
        var sprinkler = event.getSprinkler();
        var playerLocation = user.getPlayer().getLocation();

        if (isTooClose(sprinkler, playerLocation)) {
            GamePlayerUtil.playSound(user, Sound.ENTITY_VILLAGER_NO);
            MessageUtil.sendMessage(user, I18N.BEESWARM_WORLD_CONSTRUCTION_SPRINKLER_TOO_CLOSE);
            event.setCancelled(true);
        }
    }

}
