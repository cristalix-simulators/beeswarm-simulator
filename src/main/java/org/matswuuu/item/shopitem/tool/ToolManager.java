package org.matswuuu.item.shopitem.tool;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.user.*;
import org.matswuuu.user.data.Equipment;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RepeatingTask(period = 1)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class ToolManager extends BukkitRunnable implements Listener, MessageListener {

    Map<UUID, Boolean> active = new HashMap<>();
    UserService userService;
    FieldService fieldService;
    CooldownManager cooldownManager;

    private void click(UUID uuid) {
        val player = Bukkit.getPlayer(uuid);
        User user = player.getBungeePlayer();

        val actionId = "dig";
        if (!cooldownManager.isOnCooldown(user, actionId)) {
            new AdvancedModTransfer().send("bss:mouse_click", player);
            dig(user);

            val tool = (Tool) user.getEquipment().get(Equipment.TOOL);
            val cooldown = tool.getCooldown();
            cooldownManager.cooldown(user, actionId, TimeUnit.MILLISECONDS, cooldown, false);
        }
    }

    @Override
    public void run() {
        for (val e : active.entrySet())
            if (e.getValue()) click(e.getKey());
    }

    @MessageHandler(channel = "bss:mouse_update")
    private void mouseUpdate(Player player, AdvancedModTransfer data) {
        val state = data.readBoolean();
        val uuid = player.getUniqueId();

        active.put(uuid, state);
    }

    private void dig(User user) {
        val tool = (Tool) user.getEquipment().get(Equipment.TOOL);
        if (tool == null) return;

        val pollen = tool.getPollen();
        val patches = tool.getPatches();
        val pattern = tool.getPattern();
        val color = tool.getColor();

        val blocks = pattern.getBlocks(patches, user.getPlayer());
        for (val l : blocks) {
            val fb = fieldService.getFlowerBlock(l.getBlock());
            if ((fb == null) || (fb.getBlock().getType() != Material.RED_ROSE)) continue;

            val multiplier = color == fb.getColor() ? 2 : 1;

            fb.decrease();
            userService.collectPollen(user, fb, multiplier * pollen *
                    user.getStats().get(Stats.TOOL_POLLEN));
        }
    }

    @EventHandler
    public void onPlayerEquipShopItem(UserEquipShopItemEvent event) {
        if (!(event.getItem() instanceof Tool tool)) return;

        val user = event.getUser();
        val player = user.getPlayer();

        user.getEquipment().put(Equipment.TOOL, tool);

        val inventory = player.getInventory();
        val itemStack = tool.getTexture();

        for (int i = 0; i < 9; i++)
            inventory.setItem(i, itemStack);

        new AdvancedModTransfer()
                .writeDouble(tool.getCooldown())
                .send("bss:update_cooldown", player);
    }

    @EventHandler
    public void onPlayerClick(PlayerInteractEvent event) {
        val action = event.getAction();
        if ((action != Action.LEFT_CLICK_AIR) && (action != Action.LEFT_CLICK_BLOCK)) return;

        val payer = event.getPlayer();
        val uuid = payer.getUniqueId();

        click(uuid);
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        val user = event.getUser();
        val uuid = user.getId();

        active.remove(uuid);
    }

}

