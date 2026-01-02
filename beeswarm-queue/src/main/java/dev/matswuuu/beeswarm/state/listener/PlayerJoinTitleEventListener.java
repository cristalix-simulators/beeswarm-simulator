package dev.matswuuu.beeswarm.state.listener;

import com.destroystokyo.paper.Title;
import dev.matswuuu.beeswarm.state.StateService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.queue.configuration.queue.QueueProperties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinTitleEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    QueueProperties queueProperties;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var title = Title.builder()
                .title(queueProperties.getTitle())
                .subtitle("§cИщем свободные сервера!")
                .stay(Integer.MAX_VALUE)
                .fadeIn(0)
                .fadeOut(0)
                .build();
        player.sendTitle(title);
    }

}
