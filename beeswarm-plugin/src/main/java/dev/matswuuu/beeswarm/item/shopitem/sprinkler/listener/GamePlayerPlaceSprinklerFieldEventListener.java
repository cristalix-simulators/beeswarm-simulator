package dev.matswuuu.beeswarm.item.shopitem.sprinkler.listener;

import dev.matswuuu.beeswarm.event.sprinkler.GamePlayerPlaceSprinklerEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Sound;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerPlaceSprinklerFieldEventListener {

    FieldService fieldService;

    @GenericEventHandler
    public void onEvent(GamePlayerPlaceSprinklerEvent event) {
        var user = event.getGamePlayer();
        var field = fieldService.getField(user);
        var playerLocation = user.getPlayer().getLocation().clone().add(1, 0, 1);
        var flowerBlock = fieldService.getFlowerBlock(playerLocation);

        if (field == null || flowerBlock == null) {
            GamePlayerUtil.playSound(user, Sound.ENTITY_VILLAGER_NO);
            MessageUtil.sendMessage(user, "beeswarm.field.notification");
            event.setCancelled(true);
        } else if (field.getFieldColor() == Field.FieldColor.INFINITIVE) {
            GamePlayerUtil.playSound(user, Sound.ENTITY_VILLAGER_NO);
            MessageUtil.sendMessage(user, "beeswarm.field.notification1");
            event.setCancelled(true);
        } else {
            event.setField(field);
            event.setFlowerBlock(flowerBlock);
        }
    }

}
