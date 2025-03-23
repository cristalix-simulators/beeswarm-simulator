package dev.matswuuu.beeswarm.item.special.microconverter;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.hive.PollenConversionService;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerUseMicroConverterListener {

    PollenConversionService pollenConversionService;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<MicroConverter> event) {
        var gamePlayer = event.getGamePlayer();
        var statMap = gamePlayer.getStatMap();
        var capacity = statMap.getValue(StatName.CAPACITY) * statMap.getValue(StatName.CAPACITY_MULTIPLIER);

        if (gamePlayer.getPollen() < capacity * 0.8) {
            event.setAmount(0);
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_CHAT_ITEM_USABLE_MICRO_CONVERTER_LOW_POLLEN);
        } else {
            if (!pollenConversionService.instantConvert(gamePlayer, gamePlayer.getPollen())) event.setAmount(0);
        }
    }
}
