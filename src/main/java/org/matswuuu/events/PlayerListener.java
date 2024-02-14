package org.matswuuu.events;

import kotlin.Unit;
import me.func.mod.Anime;
import me.func.mod.events.VisualModLoadEvent;
import me.func.mod.ui.Glow;
import me.func.mod.ui.token.Token;
import me.func.mod.ui.token.TokenGroup;
import me.func.protocol.data.color.GlowColor;
import me.func.protocol.data.emoji.Emoji;
import me.func.protocol.world.GlowingPlace;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.matswuuu.Main;
import org.matswuuu.Shop;
import org.matswuuu.annotations.Event;
import org.matswuuu.item.ingredients.Egg;
import org.matswuuu.item.shopItem.armor.Bag;
import org.matswuuu.item.shopItem.sprinkler.Sprinkler;
import org.matswuuu.utils.ItemBuilder;
import org.matswuuu.utils.Utils;
import org.matswuuu.hive.Hive;
import org.matswuuu.field.Field;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.item.shopItem.tool.Tool;
import org.matswuuu.user.User;
import org.matswuuu.utils.Worlds;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.event.PlayerWadaLoaded;
import ru.cristalix.wada.module.skills.ISkillsOverlay;
import ru.cristalix.wada.module.skills.SkillElement;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;

import static org.matswuuu.hive.Hive.convert;

@Event
public class PlayerListener implements Listener {
    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        World playerWorld = player.getWorld();
        World startWorld = Worlds.START.getWorld();

        if (playerWorld.equals(startWorld)) SlotManager.showAll(player);
        else SlotManager.hideAll(player);
    }

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        Player player = event.getPlayer();
        User user = new User(player.getUniqueId());

        for (Treat treat : Treat.values()) {
            user.getItems().put(treat, 999_999);
        }
        for (Egg treat : Egg.values()) {
            user.getItems().put(treat, 999_999);
        }

        event.allow();

        player.setGameMode(GameMode.ADVENTURE);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        User user = User.getUser(player);
        User.getPlayers().remove(player.getUniqueId());

        Sprinkler sprinkler = (Sprinkler) user.getEquipment().get(User.Equipment.SPRINKLER);
        if (sprinkler != null) sprinkler.removeAll(user);
    }

    @EventHandler
    public void onPlayerWadaLoaded(PlayerWadaLoaded event) {
        registerChannels();
        event.getPlayer().setAllowFlight(true); // todo: remove
    }

    @EventHandler
    public void onVisualModLoad(VisualModLoadEvent event) {
        Player player = event.getPlayer();

        Anime.tooltipRender(player, true);

        GlowingPlace convertPlace = Glow.addPlace(
                GlowColor.GREEN_LIGHT,
                -10.5,
                101,
                17.5,
                (p -> {
                    convert(p);
                    return null;
                })
        );

        Glow.showPlace(player, convertPlace);
        Hive.setConvertPlace(convertPlace);
    }

    @EventHandler
    public void onBeeSwarmLoaded(PlayerBeeSwarmLoaded event) {
        Player player = event.getPlayer();;

        for (int i = 0; i < 25; i++) SlotManager.createSlot(player, i);

        Tool.SCOOPER.buy(User.getUser(player));
        Bag.POUCH.buy(User.getUser(player));
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();;

        Hive.stopConvert(player);
    }

    @EventHandler
    public void onPlayerInteract(PlayerAnimationEvent event) {
        Player player = event.getPlayer();
        User user = User.getUser(player);
        user.setHoney(123_123_123_123_123L);
        Tool tool = (Tool) user.getEquipment().get(User.Equipment.TOOL);
        if (tool != null) tool.dig(user);
    }

    private void registerChannels() {
        ModTransfer.registerChannel("beeswarm:click_slot", SlotManager::openSlot);
        ModTransfer.registerChannel("beeswarm:hive_item", SlotManager::hiveItem);

        ModTransfer.registerChannel("beeswarm:f_convert", Hive::finishConvert);

        ModTransfer.registerChannel("beeswarm:sprinkler", Sprinkler::use);

        ModTransfer.registerChannel("beeswarm:shop_scroll", (p, data) ->
                Shop.valueOf(data.readString()).scroll(p, data)
        );

        ModTransfer.registerChannel("beeswarm:shop_buy", (p, data) ->
                Shop.valueOf(data.readString()).buy(p, data)
        );
    }
}
