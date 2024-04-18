package org.matswuuu.item.shopitem.tool;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.item.PlayerEquipShopItemEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ToolManager implements Listener {
    Map<UUID, Pair<Long, Boolean>> active = new HashMap<>();
    UserManager userManager;
    FieldManager fieldManager;

    @Inject
    public ToolManager(UserManager userManager, FieldManager fieldManager) {
        this.userManager = userManager;
        this.fieldManager = fieldManager;

        ModTransfer.registerChannel("bss:mouse_update", this::mouseUpdate);
    }

    private void mouseUpdate(Player player, ModTransfer data) {
        val state = data.readBoolean();

        val uuid = player.getUniqueId();
        active.put(uuid, new Pair<>(System.currentTimeMillis(), state));
    }

    private void dig(User user) {
        val tool = (Tool) user.getEquipment().get(User.Equipment.TOOL);
        if (tool == null) return;

        val player = user.getPlayer();
        val pollen = tool.getPollen();
        val patches = tool.getPatches();
        val pattern = tool.getPattern();

        val blocks = pattern.getBlocks(patches, player);
        for (val l : blocks) {
            val fb = fieldManager.getFlowerBlock(l.getBlock());
            if ((fb == null) || (fb.getBlock().getType() != Material.WOOL)) continue;

            fb.decrease();
            fieldManager.addPollen(player, fb, pollen * user.getStats().get(Stats.TOOL_POLLEN));
        }
    }

    @EventHandler
    public void onPlayerEquipShopItem(PlayerEquipShopItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof Tool tool)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        user.getEquipment().put(User.Equipment.TOOL, tool);

        val inventory = player.getInventory();
        val itemStack = tool.getItemStack();

        for (int i = 0; i < 9; i++)
            inventory.setItem(i, itemStack);

        new ModTransfer()
                .writeDouble(tool.getCooldown())
                .send("bss:update_cooldown", player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        val uuid = player.getUniqueId();

        active.remove(uuid);
    }

    @RepeatingTask(period = 1)
    public class MouseExecutor extends BukkitRunnable {

        @Override
        public void run() {
            val current = System.currentTimeMillis();

            for (val e : active.entrySet()) {
                val uuid = e.getKey();
                val player = Bukkit.getPlayer(uuid);
                User user = player.getBungeePlayer();

                val pair = e.getValue();
                if (!pair.getSecond()) continue;

                val last = pair.getFirst();
                val tool = (Tool) user.getEquipment().get(User.Equipment.TOOL);
                val cooldown = tool.getCooldown();
                if (last < current - cooldown) {
                    new ModTransfer().send("bss:mouse_click", player);
                    dig(user);
                    active.put(uuid, new Pair<>(current, true));
                }
            }
        }
    }
}

