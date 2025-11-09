package dev.matswuuu.beeswarm.structure.instantconverter;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.hive.PollenConversionService;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InstantConverterManager {

    BeeSwarmGamePlayerService playerService;
    PollenConversionService pollenConversionService;

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<InstantConverter> event) {
        var user = event.getGamePlayer();
        var items = user.getItems();

        if (!items.containsKey(ItemName.TICKET)) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_TICKETS);
            event.setCancelled(true);
            return;
        }

        if (pollenConversionService.instantConvert(user, user.getPollen()))
            playerService.addItem(user, ItemName.TICKET, -1);
        else event.setCancelled(true);
    }

}
