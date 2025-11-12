package dev.matswuuu.beeswarm.passive.listener;

import dev.matswuuu.beeswarm.event.BeeSwarmModLoadedEvent;
import dev.matswuuu.beeswarm.passive.PassiveAbilityService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmModLoadedPassiveAbilityEventListener
        implements BukkitEventListener<BeeSwarmModLoadedEvent> {

    PassiveAbilityService passiveAbilityService;

    @Override
    public void onEvent(BeeSwarmModLoadedEvent event) {
        var gamePlayer = event.getGamePlayer();
        passiveAbilityService.updatePassives(gamePlayer);
    }

}
