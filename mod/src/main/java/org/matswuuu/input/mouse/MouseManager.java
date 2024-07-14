package org.matswuuu.input.mouse;

import dev.xdark.clientapi.event.input.MousePress;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class MouseManager implements InitializableManager {

    long last;

    @Override
    public void initialize() {
        Enginex.registerEvent(MousePress.class, event -> {
            val current = System.currentTimeMillis();
            if (event.getButton() != 0 || !event.getState() ||
                    Enginex.getCurrentScreen() != null || last + 500 > current) return;

            new AdvancedModTransfer().send("bss:click");
            last = current;
        });
    }

}
