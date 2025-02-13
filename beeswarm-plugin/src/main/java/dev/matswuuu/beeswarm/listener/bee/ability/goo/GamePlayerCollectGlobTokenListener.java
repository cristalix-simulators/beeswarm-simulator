package dev.matswuuu.beeswarm.listener.bee.ability.goo;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.goo.Glob;
import dev.matswuuu.beeswarm.item.special.goo.GooManager;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectGlobTokenListener {

    GooManager gooManager;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Glob> event) {
        var token = event.getToken();
        var radius = token.getRadius();
        var loc = token.getLocation();
        var pos1 = loc.clone().add(radius, 0, radius);
        var pos2 = loc.clone().add(-radius, 0, -radius);

        var blocks = Utils.getVolume(pos1, pos2).stream()
                .map(Location::getBlock)
                .collect(Collectors.toList());
        blocks.removeFirst();
        blocks.remove(radius * 2 - 1);
        blocks.removeLast();
        blocks.remove(blocks.size() - radius * 2);

        gooManager.setGoo(blocks.toArray(Block[]::new));
    }

}