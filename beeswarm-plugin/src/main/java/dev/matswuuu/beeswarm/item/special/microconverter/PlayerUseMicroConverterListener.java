package dev.matswuuu.beeswarm.item.special.microconverter;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.hive.PollenConversionService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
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
        var user = event.getGamePlayer();
        if (!pollenConversionService.instantConvert(user, user.getPollen())) event.setAmount(0);
    }
}
