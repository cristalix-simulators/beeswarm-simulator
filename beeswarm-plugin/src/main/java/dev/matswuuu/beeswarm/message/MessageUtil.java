package dev.matswuuu.beeswarm.message;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import ru.cristalix.core.i18n.I18n;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@UtilityClass
public class MessageUtil {

    private static final Map<UUID, Long> cooldown = new HashMap<>();

    public void sendMessage(User user, String message, Object... args) {
        var playerId = user.getId();
        var current = System.currentTimeMillis();
        if (cooldown.containsKey(playerId) && (current < cooldown.get(playerId))) return;
        cooldown.put(playerId, current + 500);

        ModTransferManager.get().sendBulk(MessageChannel.SEND_NOTIFICATION, user, I18n.of(message, args));
    }

    public void sendAll(String message, Object... args) {
        for (var player : Bukkit.getOnlinePlayers()) {
            var gamePlayer = GamePlayerUtil.getGamePlayer(player);
            sendMessage(gamePlayer, message, args);
        }
    }

}
