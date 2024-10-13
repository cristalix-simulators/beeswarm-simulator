package dev.matswuuu.beeswarm.mod.utils;

import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class CommandUtils {

    private final Map<String, Long> cooldown = new HashMap<>();

    public void sendCommand(String command, Object... args) {
        val current = System.currentTimeMillis();
        if (cooldown.containsKey(command) &&
                cooldown.get(command) > current) return;
        cooldown.put(command, current + 1);

        val out = new StringBuilder("/" + command);
        for (val arg : args)
            out.append(" ").append(arg);

        Enginex.getClientApi().chat().sendChatMessage(out.toString());
    }

}
