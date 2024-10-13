package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.experimental.UtilityClass;
import ru.cristalix.core.i18n.I18n;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@UtilityClass
public class MessageUtil {

    private static final Map<UUID, Long> cooldown = new HashMap<>();

    public void sendMessage(User user, String message, Object... args) {
        var uuid = user.getId();
        var current = System.currentTimeMillis();
        if (cooldown.containsKey(uuid) && (current < cooldown.get(uuid))) return;

        cooldown.put(uuid, current + 3_000);
        ModTransferManager.get().send(ModTransferChannel.SEND_NOTIFICATION, user, I18n.of(message, args));
    }

}
