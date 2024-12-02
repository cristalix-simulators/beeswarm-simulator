package dev.matswuuu.beeswarm.queue.listener.player;

import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerChatListener {

    List<UUID> operators;

    @GenericEventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        var id = event.getPlayer().getUniqueId();
        event.setCancelled(!operators.contains(id));
    }

}
