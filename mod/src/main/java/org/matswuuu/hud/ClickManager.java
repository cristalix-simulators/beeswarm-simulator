package org.matswuuu.hud;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Mouse;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClickManager implements InitializableManager {
    
    boolean previousState;

    @Override
    public void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            if (Enginex.getPlayer().isCreative() || (Enginex.getCurrentScreen() != null)) return;

            val state = Mouse.isButtonDown(0);
            if (previousState != state) {
                previousState = state;

                new AdvancedModTransfer()
                        .writeBoolean(state)
                        .send("bss:mouse_update");
            }
        });

        AdvancedModTransfer.registerChannel("bss:mouse_click", data ->
                Enginex.getMinecraft().leftClickMouse());
    }
    
}
