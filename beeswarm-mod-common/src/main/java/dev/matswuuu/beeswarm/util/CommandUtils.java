package dev.matswuuu.beeswarm.util;

import dev.xdark.clientapi.event.chat.ChatSend;
import lombok.experimental.UtilityClass;
import lombok.val;
import gg.cristalix.enginex.Enginex;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@UtilityClass
public class CommandUtils {

    private final Set<String> registeredCommands = new HashSet<>();

    static {
        registerCommand("/mod:help", args -> {
            Enginex.sendChatMessage(registeredCommands);
        });
    }

    public void registerCommand(String command, Consumer<String[]> consumer) {
        val c = command.startsWith("/") ? command : "/" + command;
        registeredCommands.add(c);
        Enginex.registerEvent(ChatSend.class, event -> {
            val message = event.getMessage();
            if (message.startsWith(c)) {
                val args = message.replaceFirst(c, "").split(" +");
                consumer.accept(args);
                event.setCancelled(true);
            }
        });
    }

    public void sendCommand(String command, Object... args) {
        CooldownUtil.execute(command, () -> {
            val out = new StringBuilder("/" + command);
            for (val arg : args) {
                out.append(" ").append(arg);
            }

            Enginex.getClientApi().chat().sendChatMessage(out.toString());
        }, 1, TimeUnit.SECONDS);
    }

}
