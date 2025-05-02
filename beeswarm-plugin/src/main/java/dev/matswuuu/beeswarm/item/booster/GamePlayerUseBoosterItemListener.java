package dev.matswuuu.beeswarm.item.booster;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.service.BoosterService;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerUseBoosterItemListener {

    BoosterService boosterService;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<BoosterItem> event) {
        var playerId = event.getGamePlayer().getId();
        var item = event.getItem();
        var booster = Booster.builder()
                .name(item.getName())
                .type(item.getType())
                .buyer(playerId)
                .endTime(item.getDuration().toMillis())
                .buff(item.getBuff())
                .value(item.getValue())
                .build();

        boosterService.startBooster(booster);
    }

}
