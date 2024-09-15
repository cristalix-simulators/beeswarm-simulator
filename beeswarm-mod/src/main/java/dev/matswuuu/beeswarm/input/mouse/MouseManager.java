package dev.matswuuu.beeswarm.input.mouse;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.lifecycle.GameTickPost;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Mouse;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class MouseManager implements Manager {

    long cooldown;
    long next;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.TOOL_COOLDOWN_UPDATE,
                long.class, cooldown -> this.cooldown = cooldown
        );
    }

    @Override
    public void initialize() {
        Enginex.registerEvent(GameTickPost.class, event -> {
            if (!Mouse.isButtonDown(0) ||
                    Enginex.getScreen() != null ||
                    Enginex.getCurrentScreen() != null) return;

            val current = System.currentTimeMillis();
            if (next > current) return;

            Enginex.getMinecraft().leftClickMouse();
            next = current + cooldown;
        });
    }

}
