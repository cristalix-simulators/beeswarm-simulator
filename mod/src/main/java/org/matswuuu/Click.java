package org.matswuuu;

import dev.xdark.clientapi.event.input.MousePress;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.concurrent.TimeUnit;

public class Click {
    private static boolean clicked = false;
    private static int cooldown;

    public static void initialize() {
        Enginex.registerEvent(MousePress.class, (event) -> {
            if (!event.getState() || (event.getButton() != 0)) return;

            if (clicked) {
                event.setCancelled(true);
                return;
            }

            clicked = true;

            Enginex.getClientApi().syncExecutorService().schedule(() -> {
                clicked = false;

                new ModTransfer().send("beeswarm:block_click");
            }, cooldown, TimeUnit.MILLISECONDS);
        });
    }

    public static void updateCooldown(ModTransfer data) {
        Enginex.sendChatMessage(cooldown);
        cooldown = data.readInt();
    }
}
