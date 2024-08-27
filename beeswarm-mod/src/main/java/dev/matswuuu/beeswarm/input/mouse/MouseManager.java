package dev.matswuuu.beeswarm.input.mouse;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.input.MousePress;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class MouseManager implements Manager {

    long last;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(MousePress.class, event -> {
            val current = System.currentTimeMillis();
            if (event.getButton() != 0 ||
                    !event.getState() ||
                    Enginex.getCurrentScreen() != null ||
                    Enginex.getScreen() != null ||
                    last + 500 > current) return;

            ModTransferManager.get().send(ModTransferChannel.CLICK);
            last = current;
        });
    }

}
