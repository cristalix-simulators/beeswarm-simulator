package dev.matswuuu.beeswarm.queue.listener.player;

import com.destroystokyo.paper.Title;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.queue.util.Constants;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerJoinTitleListener {

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var properties = PlayerUtil.getEntity(player).g.properties;

        String subtitle;
        if (properties.containsKey(Constants.RESTART_KEY) &&
                properties.get(Constants.RESTART_KEY).isEmpty()) {
            subtitle = "Перезагрузка";
        } else {
            subtitle = "Ищем свободные сервера";
        }

        var title = Title.builder()
                .fadeIn(0)
                .fadeOut(0)
                .stay(Integer.MAX_VALUE)
                .title(new TranslatableComponent(I18N.BEESWARM_QUEUE_TITLE))
                .subtitle(subtitle) // todo: i18n
                .build();
        event.getPlayer().sendTitle(title);
    }

}
