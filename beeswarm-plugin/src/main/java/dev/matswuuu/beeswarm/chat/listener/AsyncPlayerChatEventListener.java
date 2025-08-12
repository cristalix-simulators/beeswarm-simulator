package dev.matswuuu.beeswarm.chat.listener;

import dev.matswuuu.beeswarm.chat.ChatConstant;
import dev.matswuuu.beeswarm.chat.event.PlayerChatEvent;
import dev.matswuuu.beeswarm.util.Topics;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.IRealmService;

import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AsyncPlayerChatEventListener
        implements BukkitEventListener<AsyncPlayerChatEvent> {

    IRealmService realmService;
    ReplyingKafkaTemplate<String, Object, Object> kafkaTemplate;
    Wada wada;

    @Override
    public boolean isIgnoringCancelled() {
        return true;
    }

    @Override
    public void onEvent(AsyncPlayerChatEvent event) {
        event.setCancelled(true);

        var playerId = event.getPlayer().getUniqueId();
        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        var message = event.getMessage();
        var metadata = Map.<String, Object>of(
                ChatConstant.REALM, realmService.getCurrentRealmInfo().getRealmId().getId(),
                ChatConstant.VIP, gamePlayer.isVip()
        );

        var chatEvent = PlayerChatEvent.builder()
                .playerId(playerId)
                .chatId(wada.getMultiChatManager().getGlobalChat().getChatId())
                .message(message)
                .metadata(metadata)
                .build();
        kafkaTemplate.send(Topics.CHAT, chatEvent);
        log.info("{} chat '{}'", playerId, message);
    }

}
