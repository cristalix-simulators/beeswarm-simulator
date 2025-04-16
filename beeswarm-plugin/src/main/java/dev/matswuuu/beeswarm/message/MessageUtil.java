package dev.matswuuu.beeswarm.message;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.experimental.UtilityClass;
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
        cooldown.put(playerId, current + 100);

        ModTransferManager.get().sendBulk(MessageChannel.SEND_NOTIFICATION, user, I18n.of(message, args));
    }

}
