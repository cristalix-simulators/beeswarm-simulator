package org.matswuuu.item.shopitem.tool;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ToolManager implements Listener, MessageListener {

    @Getter
    Set<UUID> active = new HashSet<>();
    UserDataService userDataService;
    UserService userService;
    FieldService fieldService;
    CooldownService cooldownService;

    @MessageHandler(channel = "bss:mouse_update")
    private void mouseUpdate(Player player, AdvancedModTransfer data) {
        var uuid = player.getUniqueId();
        if (active.contains(uuid)) active.remove(uuid);
        else active.add(uuid);
    }

    public void click(UUID uuid) {
        var user = userDataService.getUser(uuid);

        var actionId = "dig";
        if (!cooldownService.isOnCooldown(user, actionId)) {
            dig(user);

            var tool = (Tool) user.getEquipment().get(Equipment.TOOL);
            var cooldown = tool.getCooldown();
            cooldownService.cooldown(user, actionId, TimeUnit.MILLISECONDS, cooldown, false);
        }
    }

    private void dig(User user) {
        var tool = (Tool) user.getEquipment().get(Equipment.TOOL);
        if (tool == null) return;

        var pollen = tool.getPollen();
        var patches = tool.getPatches();
        var pattern = tool.getPattern();
        var color = tool.getColor();

        var blocks = pattern.getBlocks(patches, user.getPlayer());
        for (var l : blocks) {
            var fb = fieldService.getFlowerBlock(l.getBlock());
            if ((fb == null) || (fb.getBlock().getType() != Material.RED_ROSE)) continue;

            var multiplier = color == fb.getColor() ? 2 : 1;

            fb.decrease();
            userService.collectPollen(user, fb, multiplier * pollen *
                    user.getStats().get(Stats.TOOL_POLLEN));
        }
    }

    @EventHandler
    public void onPlayerClick(PlayerInteractEvent event) {
        var action = event.getAction();
        if ((action != Action.LEFT_CLICK_AIR) && (action != Action.LEFT_CLICK_BLOCK)) return;

        var payer = event.getPlayer();
        var uuid = payer.getUniqueId();

        click(uuid);
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        var user = event.getUser();
        var uuid = user.getId();

        active.remove(uuid);
    }

}

