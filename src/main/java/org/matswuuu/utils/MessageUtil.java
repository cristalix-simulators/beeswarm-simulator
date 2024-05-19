package org.matswuuu.utils;

import lombok.experimental.UtilityClass;
import org.matswuuu.user.User;
import ru.cristalix.core.i18n.I18n;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@UtilityClass
public class MessageUtil {

    private static final Map<UUID, Long> cooldown = new HashMap<>();

    public void sendMessage(User user, String message, Object... args) {
        var uuid = user.getUuid();
        var current = System.currentTimeMillis();
        if (cooldown.containsKey(uuid) && cooldown.get(uuid) < current - 1_000) return;

        cooldown.put(uuid, current);

//        new AdvancedModTransfer()
//                .writeString(I18n.of(message, args))
//                .send("bss:notify", user);
    }

}
