package dev.matswuuu.beeswarm.util;

import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.xdark.clientapi.event.chat.ChatSend;
import gg.cristalix.enginex.element.Text;
import lombok.experimental.UtilityClass;
import lombok.val;
import gg.cristalix.enginex.Enginex;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@UtilityClass
public class CommandUtils {

    public void registerCommand(String command, Consumer<String[]> consumer) {
        val c = command.startsWith("/") ? command : "/" + command;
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
