package org.matswuuu;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.block.BlockLeftClick;
import dev.xdark.clientapi.event.input.MousePress;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Click {
    private static boolean clicked = false;
    private static int cooldown;

    public static void initialize() {
        Enginex.registerEvent(MousePress.class, (event) -> {
            if (Enginex.getScreen() != null) return;
            if (!event.getState() || (event.getButton() != 0)) return;

            if (clicked) {
                event.setCancelled(true);
                return;
            }

            clicked = true;
            Enginex.getClientApi().syncExecutorService().schedule(() ->
                    clicked = false, cooldown, TimeUnit.MILLISECONDS
            );
        });
    }

    public static void updateCooldown(ModTransfer data) {
        cooldown = (int) (data.readDouble() * 1_000);
    }
}
