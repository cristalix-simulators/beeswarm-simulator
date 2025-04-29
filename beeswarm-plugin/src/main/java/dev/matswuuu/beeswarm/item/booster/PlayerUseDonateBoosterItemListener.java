package dev.matswuuu.beeswarm.item.booster;

import dev.matswuuu.beeswarm.booster.service.BoosterService;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.util.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerUseDonateBoosterItemListener {

    BoosterService boosterService;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<BoosterItem> event) {
        var playerId = event.getGamePlayer().getId();
        var booster = event.getItem().getBooster(playerId);
        boosterService.startBooster(booster);
    }

}
