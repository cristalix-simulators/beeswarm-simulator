package dev.matswuuu.beeswarm.mod.input.bind;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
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

    final SoundManager soundManager;

    long cooldown;
    boolean wasOnFlower;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.TOOL_COOLDOWN_UPDATE,
                long.class, cooldown -> this.cooldown = cooldown
        );
    }

    private void playSound() {
        CooldownUtil.execute("collect-pollen-sound", () -> {
            if (wasOnFlower) soundManager.playSound("collect-pollen");
        }, 600);
    }

    @Override
    public void initialize() {
        Enginex.registerEvent(MousePress.class, event -> playSound());
        Enginex.registerEvent(GameTickPre.class, event -> {
            val player = Enginex.getPlayer();
            val block = Enginex.getWorld().getBlockState(player.getX(), player.getY(), player.getZ());
            wasOnFlower = EntityBee.POLLEN_ID.contains(block.getId());
        });
        Enginex.registerEvent(GameTickPost.class, event -> {
            if (!Mouse.isButtonDown(0) ||
                    Enginex.getScreen() != null ||
                    Enginex.getCurrentScreen() != null) return;

            CooldownUtil.execute("collect-pollen-mouse", () -> {
                playSound();
                Enginex.getMinecraft().leftClickMouse();
            }, cooldown);
        });
    }

}
