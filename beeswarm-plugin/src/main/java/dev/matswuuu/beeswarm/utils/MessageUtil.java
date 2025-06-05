package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.chat.ChatConstant;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@UtilityClass
public class MessageUtil {

    private static final Map<UUID, Long> cooldown = new HashMap<>();

    public void sendMessage(User user, Color color, String message, Object... args) {
        var playerId = user.getId();
        var current = System.currentTimeMillis();

        var i18n = I18n.of(message, args);
        Wada.get().getMultiChatManager().sendChatMessage(
                ChatConstant.SYSTEM_CHAT,
                new BaseComponent[]{new TranslatableComponent(i18n)},
                user.getPlayer()
        );

        if (current < cooldown.getOrDefault(playerId, 0L)) return;
        cooldown.put(playerId, current + 250);

        ModTransferManager.get().sendBulk(MessageChannel.SEND_NOTIFICATION, user, color, i18n);
    }

    public void sendMessage(User user, String message, Object... args) {
        sendMessage(user, Color.RED, message, args);
    }

    public void sendMessage(Collection<? extends Player> players, Color color, String message, Object... args) {
        for (var player : players) {
            var gamePlayer = GamePlayerUtil.getGamePlayer(player);
            sendMessage(gamePlayer, color, message, args);
        }
    }

    public void sendMessage(Collection<? extends Player> players, String message, Object... args) {
        sendMessage(players, Color.RED, message, args);
    }

    public void sendAll(Color color, String message, Object... args) {
        sendMessage(Bukkit.getOnlinePlayers(), color, message, args);
    }

    public void sendAll(String message, Object... args) {
        sendAll(Color.RED, message, args);
    }

}
