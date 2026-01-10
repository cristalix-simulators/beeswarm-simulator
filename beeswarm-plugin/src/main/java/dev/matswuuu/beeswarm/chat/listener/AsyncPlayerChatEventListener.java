package dev.matswuuu.beeswarm.chat.listener;

import dev.matswuuu.beeswarm.booster.BoosterService;
import dev.matswuuu.beeswarm.chat.ChatConstant;
import dev.matswuuu.beeswarm.chat.event.PlayerChatPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.IRealmService;

import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AsyncPlayerChatEventListener
        implements BukkitEventListener<AsyncPlayerChatEvent> {

    IRealmService realmService;
    Wada wada;
    ISocketClient socketClient;
    private final PlayerChatMessageListener playerChatMessageListener;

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

        var chatEvent = PlayerChatPayload.builder()
                .playerId(playerId)
                .chatId(wada.getMultiChatManager().getGlobalChat().getChatId())
                .message(message)
                .metadata(metadata)
                .build();
        socketClient.write(BoosterService.NAMESPACE, chatEvent);
        playerChatMessageListener.onMessageReceived(chatEvent);
        log.info("{} chat '{}'", playerId, message);
    }

}
