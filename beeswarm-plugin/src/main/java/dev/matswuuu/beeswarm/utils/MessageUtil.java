package dev.matswuuu.beeswarm.utils;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.chat.ChatConstant;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.cristalix.core.i18n.I18n;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@UtilityClass
public class MessageUtil {

    private static final Cache<UUID, Long> cooldown = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.SECONDS)
            .build();

    public void sendSystem(Player player, BaseComponent... components) {
        var multiChatManager = Wada.get().getMultiChatManager();
        if (multiChatManager.isPlayerInChat(ChatConstant.SYSTEM_CHAT, player.getUniqueId())) {
            multiChatManager.sendChatMessage(ChatConstant.SYSTEM_CHAT, components, player);
        } else {
            var globalId = multiChatManager.getGlobalChat().getChatId();
            multiChatManager.sendChatMessage(globalId, components, player);
        }
    }

    public void sendSystem(Player player, String text) {
        sendSystem(player, new TranslatableComponent(text));
    }

    public void sendMessage(User user, Color color, boolean bypass, String message, Object... args) {
        var playerId = user.getId();
        var current = System.currentTimeMillis();

        var i18n = I18n.of(message, args);
        sendSystem(user.getPlayer(), i18n);

        if (!bypass) {
            var nextAllowed = cooldown.getIfPresent(playerId);
            if (nextAllowed != null && current < nextAllowed) return;
            cooldown.put(playerId, current + 250);
        }

        ModTransferManager.get().sendBulk(MessageChannel.SEND_NOTIFICATION, user, color, i18n);
    }

    public void sendMessage(User user, Color color, String message, Object... args) {
        sendMessage(user, color, false, message, args);
    }

    public void sendMessage(User user, String message, Object... args) {
        sendMessage(user, Palette.RED, message, args);
    }

    public void sendMessage(Collection<? extends Player> players, Color color, boolean bypass, String message, Object... args) {
        for (var player : players) {
            var gamePlayer = GamePlayerUtil.getGamePlayer(player);
            sendMessage(gamePlayer, color, bypass, message, args);
        }
    }

    public void sendMessage(Collection<? extends Player> players, Color color, String message, Object... args) {
        sendMessage(players, color, false, message, args);
    }

    public void sendMessage(Collection<? extends Player> players, String message, Object... args) {
        sendMessage(players, Palette.RED, message, args);
    }

    public void sendAll(Color color, boolean bypass, String message, Object... args) {
        sendMessage(Bukkit.getOnlinePlayers(), color, bypass, message, args);
    }

    public void sendAll(Color color, String message, Object... args) {
        sendMessage(Bukkit.getOnlinePlayers(), color, message, args);
    }

    public void sendAll(String message, Object... args) {
        sendAll(Palette.RED, message, args);
    }

}
