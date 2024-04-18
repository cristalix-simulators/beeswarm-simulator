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

    public ClickManager() {
        Enginex.registerEvent(MousePress.class, (event) -> {
            if ((event.getButton() != 0) || Enginex.getPlayer().isCreative()) return;

            new ModTransfer()
                    .writeBoolean(event.getState())
                    .send("bss:mouse_update");
        });

        ModTransfer.registerChannel("bss:mouse_click", data ->
                Enginex.getMinecraft().leftClickMouse());
    }
}
