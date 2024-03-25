package org.matswuuu.hud;

import dev.xdark.clientapi.event.input.MousePress;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Mouse;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClickManager {
    boolean clicked;
    long cooldown;
    ScheduledFuture<?> runnable;

    public ClickManager() {
        Enginex.registerEvent(MousePress.class, (event) -> {
            if (!event.getState() || (event.getButton() != 0) ||
                    (Enginex.getPlayer().isCreative())) return;

            if (clicked) {
                event.setCancelled(true);
                return;
            }

            clicked = true;
            Enginex.getClientApi().syncExecutorService().schedule(() ->
                    clicked = false, cooldown, TimeUnit.MILLISECONDS);
        });

        ModTransfer.registerChannel("bss:update_cooldown", data -> {
            cooldown = (long) (data.readDouble() * 1_000);
            startRunnable();
        });
    }

    private void startRunnable() {
        if (runnable != null) runnable.cancel(true);

        runnable = Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            if (Mouse.isButtonDown(0)) Enginex.getMinecraft().leftClickMouse();
        }, 0, cooldown, TimeUnit.MILLISECONDS);
    }
}
