package dev.matswuuu.beeswarm.item.booster;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.BoosterService;
import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterItem;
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
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<DonateBoosterItem> event) {
        var gamePlayer = event.getGamePlayer();
        var item = event.getItem();
        var booster = Booster.builder()
                .name(item.getName())
                .type(Booster.Type.valueOf(item.getRange()))
                .buyer(gamePlayer.getId())
                .endTime(item.getDuration().toMillis())
                .buff(item.getBuff())
                .value(item.getValue())
                .build();

        boosterService.startBooster(gamePlayer, booster);
    }

}
