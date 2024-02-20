package org.matswuuu.events;

import lombok.val;
import me.func.mod.Anime;
import me.func.mod.events.VisualModLoadEvent;
import me.func.mod.ui.Glow;
import me.func.protocol.data.color.GlowColor;
import me.func.protocol.data.color.RGB;
import me.func.protocol.data.color.Tricolor;
import me.func.protocol.world.GlowingPlace;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.matswuuu.hive.bee.token.mark.PollenMark;
import org.matswuuu.item.shopItem.Shop;
import org.matswuuu.annotations.Event;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.item.ingredients.Egg;
import org.matswuuu.item.shopItem.armor.Bag;
import org.matswuuu.item.shopItem.sprinkler.Sprinkler;
import org.matswuuu.hive.Hive;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.item.shopItem.tool.Tool;
import org.matswuuu.user.User;
import org.matswuuu.utils.Worlds;
import ru.cristalix.wada.event.PlayerWadaLoaded;
import ru.cristalix.wada.util.ModTransfer;

import java.util.UUID;

import static org.matswuuu.hive.Hive.convert;

@Event
public class PlayerListener implements Listener {
    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        val playerWorld = player.getWorld();
        val startWorld = Worlds.START.getWorld();

        if (playerWorld.equals(startWorld)) SlotManager.showAll(player);
        else SlotManager.hideAll(player);

        Worlds.getWorld(playerWorld).spawn(player);
    }

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        val player = event.getPlayer();
        event.allow();

        val user = new User(player.getUniqueId());

        for (Treat treat : Treat.values()) {
            user.getItems().put(treat, 999_999);
        }
        for (Egg treat : Egg.values()) {
            user.getItems().put(treat, 999_999);
        }

        player.setGameMode(GameMode.ADVENTURE);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        Worlds.START.spawn(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();

        val user = User.getUser(player);
        User.getUsers().remove(player.getUniqueId());

        val sprinkler = (Sprinkler) user.getEquipment().get(User.Equipment.SPRINKLER);
        if (sprinkler != null) sprinkler.removeAll(user);
    }

    @EventHandler
    public void onPlayerWadaLoaded(PlayerWadaLoaded event) {
        registerChannels();
        event.getPlayer().setAllowFlight(true); // todo: remove
    }

    @EventHandler
    public void onVisualModLoad(VisualModLoadEvent event) {
        val player = event.getPlayer();

        Anime.tooltipRender(player, true);

        val convertPlace = Glow.addPlace(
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
        val player = event.getPlayer();;

        for (int i = 0; i < 25; i++) SlotManager.createSlot(player, i);

        Tool.SCOOPER.buy(User.getUser(player));
        Bag.POUCH.buy(User.getUser(player));
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        val player = event.getPlayer();;

        BeeManager.setOnPollen(player);
        Hive.stopConvert(player);
    }

    @EventHandler
    public void onPlayerInteract(PlayerAnimationEvent event) {
        val player = event.getPlayer();
        val user = User.getUser(player);

        val tool = (Tool) user.getEquipment().get(User.Equipment.TOOL);
        if (tool != null) tool.dig(user);
    }

    private void registerChannels() {
        ModTransfer.registerChannel("beeswarm:click_slot", SlotManager::openSlot);
        ModTransfer.registerChannel("beeswarm:hive_item", SlotManager::hiveItem);

        ModTransfer.registerChannel("beeswarm:f_convert", Hive::finishConvert);
        ModTransfer.registerChannel("beeswarm:collect_t", BeeManager::collectToken);
        ModTransfer.registerChannel("beeswarm:bee_gather", BeeManager::gather);

        ModTransfer.registerChannel("beeswarm:mark_move", PollenMark::onEnter);

        ModTransfer.registerChannel("beeswarm:sprinkler", Sprinkler::use);

        ModTransfer.registerChannel("beeswarm:shop_scroll", (p, data) ->
                Shop.valueOf(data.readString()).scroll(p, data)
        );
        ModTransfer.registerChannel("beeswarm:shop_buy", (p, data) ->
                Shop.valueOf(data.readString()).buy(p, data)
        );
    }
}
