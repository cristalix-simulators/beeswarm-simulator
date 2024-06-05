package org.matswuuu.item.shopitem.tool;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.field.Field;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.*;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.wada.util.ModTransfer;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RepeatingTask(period = 1)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class ToolManager extends BukkitRunnable implements InitializableManager, JsonDeserializer<Tool> {

    Map<UUID, Boolean> active = new HashMap<>();
    UserManager userManager;
    FieldManager fieldManager;
    CooldownManager cooldownManager;

    @Override
    public void initialize() {
        ModTransfer.registerChannel("bss:mouse_update", this::mouseUpdate);
    }

    private void click(UUID uuid) {
        val player = Bukkit.getPlayer(uuid);
        User user = player.getBungeePlayer();


        val actionId = "dig";
        if (cooldownManager.isOnCooldown(user, actionId)) {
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

    private void mouseUpdate(Player player, ModTransfer data) {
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
            val fb = fieldManager.getFlowerBlock(l.getBlock());
            if ((fb == null) || (fb.getBlock().getType() != Material.WOOL)) continue;

            val multiplier = color == fb.getColor() ? 2 : 1;

            fb.decrease();
            userManager.collectPollen(user, fb, multiplier * pollen *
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
        val uuid = user.getUuid();

        active.remove(uuid);
    }

    @Override
    public Tool deserialize(JsonElement json, Type type,
                            JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val price = jsonObject.get("price").getAsLong();
        val shop = jsonObject.get("shop").getAsString();
        val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));
        val shopCost = GsonUtility.getItemMap(jsonObject.get("shopCost"));
        val patches = jsonObject.get("patches").getAsInt();
        val pollen = jsonObject.get("pollen").getAsInt();
        val cooldown = (long) jsonObject.get("cooldown").getAsDouble() * 1_000;
        val pattern = Pattern.PatternEnum.valueOf(
                jsonObject.get("pattern").getAsString()).getPattern();
        val color = jsonObject.has("color") ?
                Field.FlowerColor.valueOf(jsonObject.get("color").getAsString()) :
                Field.FlowerColor.ANY;

        return new Tool(name, localizedName, description, shop, price,
                shopCost, buffs, patches, pollen, pattern, cooldown, color);
    }

}

