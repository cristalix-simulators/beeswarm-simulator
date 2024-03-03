package org.matswuuu.events;

import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import me.func.mod.events.VisualModLoadEvent;
import me.func.mod.ui.Glow;
import me.func.protocol.data.color.GlowColor;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.matswuuu.annotations.EventListener;
import org.matswuuu.structures.Structure;
import org.matswuuu.user.User;
import ru.cristalix.wada.event.PlayerWadaLoaded;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;


@EventListener
public class PlayerListener implements Listener {
    public static final Set<Consumer<Player>> moveConsumers = new HashSet<>();

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
//        val player = event.getPlayer();
//        val user = User.getUser(player);
//        val playerWorld = player.getWorld();
//
//        new ModTransfer()
//            .writeBoolean(playerWorld.equals(Worlds.START.getWorld()))
//            .send("bss:slot_control");
//
//        val effect = (FieldEffect) user.getEffects().get(EFFECT_NAME);
//        if (effect != null) effect.controlParticles(player);
//
//        Structure.loadStructures(player);
//        Worlds.getWorld(playerWorld).spawn(player);
    }

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        val player = event.getPlayer();

        event.allow();

        val user = new User(player.getUniqueId());
        user.setHoney(123_123_123_123_123L);
        // todo: remove
//        AbstractItem.items.forEach(i -> user.getItems().put(i, 666_666));
//        user.getItems().forEach((k, v) -> System.out.println(k + ": " + v));
//        player.setGameMode(GameMode.ADVENTURE);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        //Worlds.START.spawn(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();


      //  val sprinkler = (Sprinkler) user.getEquipment().get(User.Equipment.SPRINKLER);
      //  if (sprinkler != null) sprinkler.removeAll(user);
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
                //    convert(p);
                    return null;
                })
        );
        Glow.showPlace(player, convertPlace);
      //  Hive.setConvertPlace(convertPlace);
    }

    @EventHandler
    public void onBeeSwarmLoaded(PlayerBeeSwarmLoaded event) {
        val player = event.getPlayer();

        Structure.loadStructures(player);

        //for (int i = 0; i < 25; i++) SlotManager.createSlot(player, i);

//        Tool.SCOOPER.buy(User.getUser(player));
//        Bag.POUCH.buy(User.getUser(player));
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        val player = event.getPlayer();
        moveConsumers.forEach(c -> c.accept(player));
    }

    @EventHandler
    public void onPlayerInteract(PlayerAnimationEvent event) {
        val player = event.getPlayer();

//        val tool = (Tool) user.getEquipment().get(User.Equipment.TOOL);
//        if (tool != null) tool.dig(user);
    }

    private void registerChannels() {
//        ModTransfer.registerChannel("beeswarm:click_slot", SlotManager::openSlot);
//        ModTransfer.registerChannel("beeswarm:hive_item", SlotManager::hiveItem);
//
//        ModTransfer.registerChannel("beeswarm:f_convert", Hive::finishConvert);
//        ModTransfer.registerChannel("beeswarm:collect_t", BeeManager::collectToken);
//        ModTransfer.registerChannel("beeswarm:bee_gather", BeeManager::gather);
//
//        ModTransfer.registerChannel("beeswarm:mark_move", PollenMark::onEnter);
//
//        ModTransfer.registerChannel("beeswarm:sprinkler", Sprinkler::use);
//
//        ModTransfer.registerChannel("beeswarm:shop_scroll", (p, data) ->
//                Shop.valueOf(data.readString()).scroll(p, data)
//        );
//        ModTransfer.registerChannel("beeswarm:shop_buy", (p, data) ->
//                Shop.valueOf(data.readString()).buy(p, data)
//        );
//
//        ModTransfer.registerChannel("beeswarm:open_inv", User::openInventory);
//        ModTransfer.registerChannel("beeswarm:use_inv", User::inventoryUse);
//
//        ModTransfer.registerChannel("bss:structure_press", Structure::press);
    }
}
