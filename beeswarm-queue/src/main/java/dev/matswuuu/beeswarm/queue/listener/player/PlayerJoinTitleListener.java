package dev.matswuuu.beeswarm.queue.listener.player;

import com.destroystokyo.paper.Title;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerJoinTitleListener {

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var title = Title.builder()
                .fadeIn(0)
                .fadeOut(0)
                .stay(Integer.MAX_VALUE)
                .title(new TranslatableComponent(I18N.BEESWARM_QUEUE_TITLE))
                .subtitle(new TranslatableComponent(I18N.BEESWARM_QUEUE_SUBTITLE))
                .build();
        event.getPlayer().sendTitle(title);
    }

}
