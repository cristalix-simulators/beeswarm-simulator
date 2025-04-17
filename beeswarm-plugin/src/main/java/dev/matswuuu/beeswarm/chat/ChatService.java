package dev.matswuuu.beeswarm.chat;

import dev.matswuuu.sprukkit.commons.realm.SprukkitRealmService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.permission.SprukkitPermissionService;
import dev.matswuuu.sprukkit.realm.SprukkitBukkitRealmService;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.IPlatform;
import ru.cristalix.core.IServerPlatform;
import ru.cristalix.core.chat.ChatContext;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.wada.Wada;

import java.util.HashSet;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ChatService extends ru.cristalix.core.chat.ChatService implements Listener {

    ISocketClient socketClient;
    GamePlayerService gamePlayerService;
    String socketNamespace;
    int realmId;

    public ChatService(IPlatform platform,
                       SprukkitPermissionService permissionService,
                       ISocketClient socketClient,
                       GamePlayerService gamePlayerService,
                       String socketNamespace,
                       SprukkitRealmService realmService) {
        super(platform, permissionService);
//        Wada.get().getMultiChatManager().setAutoSendChatOnJoin();
        this.socketClient = socketClient;
        this.gamePlayerService = gamePlayerService;
        this.socketNamespace = socketNamespace;
        this.realmId = realmService.getCurrentRealmInfo().getRealmId().getId();

        var coreApi = CoreApi.get();
//        coreApi.unregisterService(IChatService.class);
        coreApi.registerService(IChatService.class, this);
    }

    @Override
    public void enable() throws Exception {
        super.enable();

        var eventExecutor = IServerPlatform.get().getPlatformEventExecutor();

        eventExecutor.registerListener(AsyncPlayerChatEvent.class, this, event -> {
            var player = event.getPlayer();
            var uuid = player.getUniqueId();
            var chatView = getChatView(uuid);

            event.setCancelled(true);

            if (!player.hasPermission(IChatService.SILENCE_BYPASS) && chatView.isSilenced()) {
                I18n.sendTranslatableMessage(player, "sprukkit.chat.silenced");
            } else if (!player.hasPermission(IChatService.COOLDOWN_BYPASS) && chatView.isOnCooldown(uuid)) {
                I18n.sendTranslatableMessage(player, "sprukkit.chat.cooldown");
            } else {
                chatView.setOnCooldown(uuid);
                var packet = new PlayerSendChatMessagePacket(
                        player.getUniqueId(),
                        player.getName(),
                        realmId,
                        event.getMessage()
                );

                socketClient.write(socketNamespace, packet);
            }
        }, EventPriority.LOWEST, true);

        socketClient.registerCapability(
                Capability.builder()
                        .className(PlayerSendChatMessagePacket.class.getName())
                        .namespace(socketNamespace)
                        .notification(true)
                        .build()
        );
        socketClient.addListener(PlayerSendChatMessagePacket.class, ((_, packet) -> {
            var original = new HashSet<>(gamePlayerService.getOnlinePlayers());
            var uuid = packet.getPlayerId();
            var chatView = getChatView(uuid);

            var legacy = ChatColor.stripColor(packet.getMessage());
            var global = legacy.charAt(0) == '!';
            if (global) legacy = legacy.substring(1);

            chatView.setOnCooldown(uuid);
            var recipients = original.stream()
                    .map(OfflinePlayer::getUniqueId)
                    .collect(Collectors.toSet());
            var context = new ChatContext(legacy, global, recipients);

            var builder = new ComponentBuilder(new TextComponent());
            var finalLegacy = legacy;
            var message = chatView.getFormattedComponent(uuid, context).thenApply(m ->
                    builder.append(m).append(TextComponent.fromLegacyText(" §8[" + packet.getRealmId() + "] §7» "))
            ).thenCompose(_ ->
                    chatView.format(uuid, finalLegacy)
                            .thenApply(formattedMessage -> builder.append(formattedMessage).create())
            );

            if (message != null) {
                message.thenAccept(m -> {
                    if (m.length != 0) Bukkit.broadcast(m);
                });
            }
        }));
    }

    @Override
    public void disable() throws Exception {
        super.disable();
        HandlerList.unregisterAll(this);
    }

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);
    }

    @GenericEventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);
        setChatView(event.getPlayer().getUniqueId(), null);
    }

}
