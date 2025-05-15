package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.event.PlayerDonateEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.multiarena.MultiArenaService;

@Component
public class PlayerDonateEventListener
        implements BukkitEventListener<PlayerDonateEvent> {

    @Override
    public void onEvent(PlayerDonateEvent event) {
        var playerId = event.getPlayer().getUniqueId();


//        event.getResult()
    }

}
