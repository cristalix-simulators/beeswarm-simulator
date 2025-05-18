package dev.matswuuu.beeswarm.field.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.pollen.GamePlayerCollectPollenEvent;
import dev.matswuuu.beeswarm.reward.GivenReward;
import dev.matswuuu.beeswarm.reward.Reward;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectPollenRandomItemEventListener {

    private static final String ID = "field-random-item";

    CooldownService cooldownService;
    RewardService rewardService;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onEvent(GamePlayerCollectPollenEvent event) {
        var gamePlayer = event.getGamePlayer();
        cooldownService.cacheExecute(gamePlayer, ID, () -> {
            var rewards = event.getField().getItemDrop();
            rewardService.reward(gamePlayer, I18N.BEESWARM_FIELD_FOUND_ITEM, null, rewards);
        }, 3, TimeUnit.MINUTES);
    }

}
