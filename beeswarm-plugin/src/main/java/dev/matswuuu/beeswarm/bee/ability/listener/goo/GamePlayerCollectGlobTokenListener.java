package dev.matswuuu.beeswarm.bee.ability.listener.goo;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.goo.Glob;
import dev.matswuuu.beeswarm.field.flower.state.GooService;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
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

    GooService gooService;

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

        gooService.setGoo(4_000, blocks.toArray(Block[]::new));
    }

}