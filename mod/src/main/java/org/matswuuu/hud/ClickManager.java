package org.matswuuu.hud;

import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Mouse;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClickManager {
    boolean previousState;

    public ClickManager() {
        Enginex.registerEvent(GameLoop.class, event -> {
            if (Enginex.getPlayer().isCreative() || (Enginex.getCurrentScreen() != null)) return;

            val state = Mouse.isButtonDown(0);
            if (previousState != state) {
                previousState = state;

                new ModTransfer()
                        .writeBoolean(state)
                        .send("bss:mouse_update");
            }
        });

        ModTransfer.registerChannel("bss:mouse_click", data ->
                Enginex.getMinecraft().leftClickMouse());
    }
}
