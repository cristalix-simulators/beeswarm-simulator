package org.matswuuu.events;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import me.func.mod.events.VisualModLoadEvent;
import me.func.mod.ui.Glow;
import me.func.protocol.data.color.GlowColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.matswuuu.annotations.Manager;
import org.matswuuu.structures.StructureManagerImpl;
import org.matswuuu.structures.WorldsManager;
import ru.cristalix.wada.event.PlayerWadaLoaded;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class EventListener implements Listener {
    public static final Set<Consumer<Player>> moveConsumers = new HashSet<>();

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
    }
}
