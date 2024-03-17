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
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.matswuuu.annotations.Manager;
import ru.cristalix.wada.event.PlayerWadaLoaded;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class EventListener implements Listener {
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
