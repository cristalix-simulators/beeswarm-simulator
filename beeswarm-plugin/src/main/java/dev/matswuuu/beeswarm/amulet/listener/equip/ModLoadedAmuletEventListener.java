package dev.matswuuu.beeswarm.amulet.listener.equip;

import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.event.BeeSwarmModLoadedEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ModLoadedAmuletEventListener
        implements BukkitEventListener<BeeSwarmModLoadedEvent> {

    AmuletService amuletService;

    @Override
    public void onEvent(BeeSwarmModLoadedEvent event) {
        var gamePlayer = event.getGamePlayer();
        var amulets = gamePlayer.getItems(Amulet.class).values();
        amuletService.sendAmulet(gamePlayer, amulets);
    }

}
