package dev.matswuuu.beeswarm.chat.listener;

import dev.matswuuu.beeswarm.chat.ChatConstant;
import dev.matswuuu.beeswarm.chat.event.PlayerChatEvent;
import dev.matswuuu.beeswarm.util.Topics;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.multichat.event.PlayerMultiChatEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.wada.module.multichat.MultiChatManager;

import java.util.Map;

@Component
public class PlayerMultiChatEventListener
        implements BukkitEventListener<PlayerMultiChatEvent> {

    @Override
    public void onEvent(PlayerMultiChatEvent event) {
        event.setCancelled(true);
    }

}
