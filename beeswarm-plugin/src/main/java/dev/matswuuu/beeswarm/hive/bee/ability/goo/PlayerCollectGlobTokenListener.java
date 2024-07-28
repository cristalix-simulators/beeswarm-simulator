package dev.matswuuu.beeswarm.hive.bee.ability.goo;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.item.special.goo.GooManager;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerCollectGlobTokenListener implements Listener {

    GooManager gooManager;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Glob> event) {
        var user = event.getGamePlayer();
        var player = user.getPlayer();
        var radius = event.getToken().getRadius();
        var loc = player.getLocation().clone().subtract(0, 1, 0);
        var pos1 = loc.clone().add(radius, 0, radius);
        var pos2 = loc.clone().add(-radius, 0, -radius);

        var blocks = Utils.getVolume(pos1, pos2);
        blocks.removeFirst();
        blocks.remove(radius * 2 - 1);
        blocks.removeLast();
        blocks.remove(blocks.size() - radius * 2);

        gooManager.setGoo(blocks.stream()
                .map(Location::getBlock).toArray(Block[]::new));
    }

}