package dev.matswuuu.beeswarm.chat.listener;

import dev.matswuuu.beeswarm.booster.BoosterService;
import dev.matswuuu.beeswarm.chat.ChatFormatter;
import dev.matswuuu.beeswarm.chat.event.PlayerChatPayload;
import gg.cristalix.wada.Wada;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.entity.Entity;
import org.springframework.stereotype.Component;
import ru.cristalix.core.chat.ChatContext;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.formatting.Formatting;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerChatMessageListener {

    private static final List<ChatFormatter> PREFIXES = List.of(ChatFormatter.VIP_FORMATTER);
    private static final List<ChatFormatter> SUFFIXES = List.of(ChatFormatter.REALM_FORMATTER);

    IChatService chatService;
    ISocketClient socketClient;
    Wada wada;

    private CompletableFuture<BaseComponent> apply(List<ChatFormatter> formatters,
                                                   UUID playerId,
                                                   Map<String, Object> metadata) {
        var future = formatters.getFirst().apply(playerId, metadata).thenApply(Formatting::join);
        for (var i = 1; i < formatters.size(); i++) {
            var formatter = formatters.get(i);
            future = future.thenCompose(_ ->
                    formatter.apply(playerId, metadata).thenApply(Formatting::join));
        }
        return future;
    }

    @PostConstruct
    public void init() {
        socketClient.registerCapability(
                Capability.builder()
                        .className(PlayerChatPayload.class.getName())
                        .namespace(BoosterService.NAMESPACE)
                        .notification(true)
                        .build()
        );
        socketClient.addListener(PlayerChatPayload.class,
                (_, payload) -> onMessageReceived(payload));
    }

    public void onMessageReceived(PlayerChatPayload event) {
        var chatManager = wada.getMultiChatManager();
        var chatId = event.getChatId() == null || chatManager.getChatById(event.getChatId()) == null ?
                chatManager.getGlobalChat().getChatId() : event.getChatId();

        var chatPlayers = chatManager.getChatPlayers(chatId);

        var json = event.getJson();
        if (json != null) {
            var components = ComponentSerializer.parse(json);
            chatManager.sendChatMessage(chatId, components, chatPlayers);
            return;
        }

        var playerId = event.getPlayerId();
        var metadata = event.getMetadata();
        var legacy = ChatColor.stripColor(event.getMessage());
        var chatView = chatService.getChatView(playerId);
        var global = legacy.charAt(0) == '!';

        var recipients = chatPlayers.stream()
                .map(Entity::getUniqueId)
                .collect(Collectors.toSet());
        var context = new ChatContext(legacy, global, recipients);

        var builder = new ComponentBuilder(new TextComponent());
        apply(PREFIXES, playerId, metadata)
                .thenAccept(builder::append)
                .thenCompose(_ ->
                        chatView.getFormattedComponent(playerId, context)
                                .thenApply(builder::append)
                                .thenCompose(_ -> apply(SUFFIXES, playerId, metadata).thenAccept(builder::append))
                                .thenAccept(_ -> builder.append(TextComponent.fromLegacyText("§7 » ")))
                                .thenCompose(_ -> {
                                    var rawMessage = global ? legacy.substring(1) : legacy;
                                    return chatView.format(playerId, rawMessage)
                                            .thenApply(formattedMessage -> builder.append(formattedMessage).create());
                                })
                                .thenAccept(v -> chatManager.sendChatMessage(chatId, v, chatPlayers))
                );
    }

}
