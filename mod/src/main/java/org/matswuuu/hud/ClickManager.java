package org.matswuuu.hud;

import dev.xdark.clientapi.event.input.MousePress;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClickManager {
    long cooldown;
    boolean clicked = false;

    public ClickManager() {
        Enginex.registerEvent(MousePress.class, (event) -> {
            if (!event.getState() || (event.getButton() != 0)) return;

            if (clicked) {
                event.setCancelled(true);
                return;
            }

            clicked = true;
            Enginex.getClientApi().syncExecutorService().schedule(() ->
                    clicked = false, cooldown, TimeUnit.MILLISECONDS);
        });

        ModTransfer.registerChannel("bss:update_cooldown", data ->
                cooldown = (long) (data.readDouble() * 1_000));
    }
}
