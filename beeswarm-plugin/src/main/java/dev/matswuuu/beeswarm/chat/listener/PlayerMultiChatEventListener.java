package dev.matswuuu.beeswarm.chat.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.component.multichat.event.PlayerMultiChatEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerMultiChatEventListener
        implements BukkitEventListener<PlayerMultiChatEvent> {

    @Override
    public void onEvent(PlayerMultiChatEvent event) {
        event.setCancelled(true);
    }

}
