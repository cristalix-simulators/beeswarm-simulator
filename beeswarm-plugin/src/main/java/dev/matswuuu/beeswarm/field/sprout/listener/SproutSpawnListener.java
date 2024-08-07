package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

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
        copyBlocks(field, sprout);
    }

    private void copyBlocks(Field field, Sprout sprout) {
        var fieldMid = fieldService.getMid(field);
        var sproutMid = sprout.getMid();
        var world = gameWorldService.getGameWorld(field.getWorld()).getWorld();
        var blocks = uniqueBoundingBoxes.get(sprout.getName()).getBlocks();

        var sproutBlocks = BlockUtil.copyBlocks(fieldMid, sproutMid, world, blocks);
        sprout.getBlocks().addAll(sproutBlocks);
    }

}
