package dev.matswuuu.beeswarm.item.shopitem.sprinkler.listener;

import dev.matswuuu.beeswarm.event.sprinkler.GamePlayerPlaceSprinklerEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.shopitem.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerPlaceSprinklerConstructionDistanceEventListener {

    private boolean checkDistance(Sprinkler sprinkler, Location sprinklerLocation) {
        for (var sprinklerBlock : sprinkler.getConstructions()) {
            var loc1 = sprinklerBlock.getFlowerBlock().getLocation();
            if (loc1.getWorld().equals(sprinklerLocation.getWorld()) &&
                    loc1.distanceSquared(sprinklerLocation) < 49)
                return true;
        }
        return false;
    }

    @GenericEventHandler
    public void onEvent(GamePlayerPlaceSprinklerEvent event) {
        // todo: player sound villager no
        var user = event.getGamePlayer();
        var sprinkler = event.getSprinkler();
        var playerLocation = user.getPlayer().getLocation();

        if (checkDistance(sprinkler, playerLocation)) {
            MessageUtil.sendMessage(user, "beeswarm.sprinkler.tooclose");
            event.setCancelled(true);
        }
    }

}
