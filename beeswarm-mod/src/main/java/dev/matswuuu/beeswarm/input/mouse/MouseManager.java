package dev.matswuuu.beeswarm.input.mouse;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.beeswarm.utils.CooldownUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import dev.matswuuu.sprukkit.mod.resource.sound.SoundManager;
import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.event.lifecycle.GameTickPost;
import dev.xdark.clientapi.text.ClickEvent;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Mouse;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class MouseManager implements Manager {

    final SoundManager soundManager = ManagerInjector.getInstance().get(SoundManager.class);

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
        Enginex.registerEvent(MousePress.class, event -> {
            val player = Enginex.getPlayer();
            val block = Enginex.getWorld().getBlockState(player.getX(), player.getY(), player.getZ());

            val cooldownId = "collect-pollen-sound";
            if (BeeManager.POLLEN_ID.contains(block.getId()) &&
                    !CooldownUtil.isOnCooldown(cooldownId)) {
                CooldownUtil.setOnCooldown(cooldownId, 600);
                soundManager.playSound("collect-pollen");
            }
        });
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
