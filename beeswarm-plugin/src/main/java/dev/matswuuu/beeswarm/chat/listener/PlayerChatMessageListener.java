package dev.matswuuu.beeswarm.chat.listener;

import dev.matswuuu.beeswarm.chat.ChatFormatter;
import dev.matswuuu.beeswarm.chat.event.PlayerChatEvent;
import dev.matswuuu.beeswarm.util.Topics;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.cristalix.core.chat.*;
import ru.cristalix.core.formatting.Formatting;
import ru.cristalix.core.multichat.MultiChatService;
import ru.cristalix.core.text.TextFormat;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.event.PlayerMultiChatEvent;
import ru.cristalix.wada.util.WadaUtil;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerChatMessageListener {

    private static final List<ChatFormatter> PREFIXES = List.of(ChatFormatter.VIP_FORMATTER);
    private static final List<ChatFormatter> SUFFIXES = List.of(ChatFormatter.REALM_FORMATTER);

    IChatService chatService;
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

    @KafkaListener(
            topics = Topics.CHAT,
            groupId = "${REALM_TYPE}-${REALM_ID}-group"
    )
    public void onMessageReceived(PlayerChatEvent event) {
        var chatManager = wada.getMultiChatManager();
        var playerId = event.getPlayerId();
        var metadata = event.getMetadata();
        var chatId = chatManager.getChatById(event.getChatId()) == null ?
                chatManager.getGlobalChat().getChatId() : event.getChatId();
        var legacy = ChatColor.stripColor(event.getMessage());
        var chatView = chatService.getChatView(playerId);
        var global = legacy.charAt(0) == '!';

        var chatPlayers = chatManager.getChatPlayers(chatId);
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
