package dev.matswuuu.beeswarm.ald;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.util.CooldownUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.resource.sound.SoundManager;
import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.event.lifecycle.GameTickPost;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Mouse;
import gg.cristalix.enginex.Enginex;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class MouseManager implements Manager {

    long cooldown;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.TOOL_COOLDOWN_UPDATE,
                long.class, cooldown -> this.cooldown = cooldown
        );
    }

    @Override
    public void initialize() {
        Enginex.registerEvent(GameTickPost.class, event -> {
            if (!Mouse.isButtonDown(0) ||
                    Enginex.getScreen() != null ||
                    Enginex.getCurrentScreen() != null) return;
            CooldownUtil.execute("collect-pollen-mouse", () -> Enginex.getMinecraft().leftClickMouse(), cooldown);
        });
    }

}
