package dev.matswuuu.beeswarm.message;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.util.Color;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@UtilityClass
public class MessageUtil {

    private static final Map<UUID, Long> cooldown = new HashMap<>();

    public void sendMessage(User user, Color color, String message, Object... args) {
        var playerId = user.getId();
        var current = System.currentTimeMillis();
        if (current < cooldown.getOrDefault(playerId, 0L)) return;
        cooldown.put(playerId, current + 250);

        ModTransferManager.get().sendBulk(MessageChannel.SEND_NOTIFICATION, user, color, I18n.of(message, args));
    }

    public void sendMessage(User user, String message, Object... args) {
        sendMessage(user, Color.RED, message, args);
    }

    public void sendAll(Color color, String message, Object... args) {
        for (var player : Bukkit.getOnlinePlayers()) {
            var gamePlayer = GamePlayerUtil.getGamePlayer(player);
            sendMessage(gamePlayer, color, message, args);
        }
    }

    public void sendAll(String message, Object... args) {
        sendAll(Color.RED, message, args);
    }

}
