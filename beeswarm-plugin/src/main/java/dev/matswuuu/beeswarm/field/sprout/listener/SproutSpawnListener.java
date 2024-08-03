package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutSpawnListener implements Listener {

    GameWorldService gameWorldService;
    FieldService fieldService;
    Map<String, BoundingBox> uniqueBoundingBoxes;

    @GenericEventHandler
    public void onSproutSpawn(UserSproutSpawnEvent event) {
        var summoner = event.getGamePlayer();
        var field = event.getField();

        var fieldName = field.getLocalizedName();
        if (summoner == null)
            I18n.broadcastTranslatableMessage("beeswarm.sprout.spawned", fieldName);
        else
            I18n.broadcastTranslatableMessage("beeswarm.sprout.playerspawned",
                    summoner.getPlayer().getName(), fieldName);

        var sprout = event.getSprout();
        field.setSprout(sprout);
        copyBlocs(field, sprout);
    }

    @SuppressWarnings("deprecation")
    private void copyBlocs(Field field, Sprout sprout) {
        var fieldMid = fieldService.getMid(field);
        var sproutMid = sprout.getMid();
        var world = gameWorldService.getGameWorld(field.getWorld()).getWorld();
        var differenceX = fieldMid.getX() - sproutMid.getX();
        var differenceY = fieldMid.getY() - sproutMid.getY();
        var differenceZ = fieldMid.getZ() - sproutMid.getZ();

        var blocks = uniqueBoundingBoxes.get(sprout.getName()).getBlocks();
        var sproutBlocks = blocks.stream()
                .collect(Collectors.toMap(
                        origin -> origin,
                        target -> new Location(
                                world,
                                target.getX() + differenceX,
                                target.getY() + differenceY,
                                target.getZ() + differenceZ
                        ).getBlock())
                );
        sproutBlocks.entrySet().removeIf(b -> b.getKey().getType() == Material.AIR);

        for (var e : sproutBlocks.entrySet()) {
            var origin = e.getKey();
            var target = e.getValue();
            target.setType(origin.getType());
            target.setData(origin.getData());
        }

        sprout.getBlocks().addAll(sproutBlocks.values());
    }

}
