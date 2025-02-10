package dev.matswuuu.beeswarm.listener.field;

import com.github.benmanes.caffeine.cache.CaffeineSpec;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.pollen.GamePlayerCollectPollenEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.service.cooldown.CooldownService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectPollenRandomItemEventListener {

    private static final String ID = "field-random-item";

    CooldownService cooldownService;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onEvent(GamePlayerCollectPollenEvent event) {
        var gamePlayer = event.getGamePlayer();
        cooldownService.cacheExecute(gamePlayer, ID, () -> {
            var itemName = event.getField().getItemDrop().get();
            if (itemName == null) return;

            new RewardUserEvent(gamePlayer, I18N.BEESWARM_FIELD_FOUND_ITEM)
                    .setItems(Map.of(itemName, 1L))
                    .callEvent();
        }, 2, TimeUnit.MINUTES);
    }

}
