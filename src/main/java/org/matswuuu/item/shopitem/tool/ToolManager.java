package org.matswuuu.item.shopitem.tool;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.item.PlayerEquipShopItemEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.sprinkler.Sprinkler;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.util.ModTransfer;

import java.lang.reflect.Type;
import java.util.*;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ToolManager implements Listener {
    UserManager userManager;
    FieldManager fieldManager;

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
    public void onPlayerHandClick(PlayerAnimationEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        dig(user);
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
            val fb = fieldManager.getBlock(l.getBlock());
            if ((fb == null) || (fb.getBlock().getType() != Material.WOOL)) continue;

            fb.decrease();
            fieldManager.addPollen(player, fb, pollen * user.getStats().get(Stats.TOOL_POLLEN));
        }
    }
}
