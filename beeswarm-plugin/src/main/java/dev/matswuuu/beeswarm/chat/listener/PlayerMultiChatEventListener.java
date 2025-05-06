package dev.matswuuu.beeswarm.chat.listener;

import dev.matswuuu.beeswarm.chat.ChatConstant;
import dev.matswuuu.beeswarm.chat.event.PlayerChatEvent;
import dev.matswuuu.beeswarm.util.Topics;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventPriority;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.wada.event.PlayerMultiChatEvent;

import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerMultiChatEventListener
        implements BukkitEventListener<PlayerMultiChatEvent> {

    IRealmService realmService;
    ReplyingKafkaTemplate<String, Object, Object> kafkaTemplate;

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(PlayerMultiChatEvent event) {
        event.setCancelled(true);

        var chatData = event.getChatData();
        var chatId = chatData.getChatId();
        if (chatId.equals(ChatConstant.SYSTEM_CHAT)) return;

        var playerId = event.getPlayer().getUniqueId();
        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        var message = event.getMessage();
        var metadata = Map.<String, Object>of(
                ChatConstant.REALM, realmService.getCurrentRealmInfo().getRealmId().getId(),
                ChatConstant.VIP, gamePlayer.isVip()
        );
        kafkaTemplate.send(Topics.CHAT,
                new PlayerChatEvent(playerId, chatId, message, metadata));

        log.info("{} chat '{}'", playerId, message);
    }

}
