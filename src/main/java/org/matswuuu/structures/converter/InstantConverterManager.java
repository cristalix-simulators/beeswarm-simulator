package org.matswuuu.structures.converter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class InstantConverterManager implements Listener {
    ItemManager itemManager;

    @EventHandler
    public void onPlayerPressStructure(PlayerPressStructureEvent event) {
        val structure = event.getStructure();
        if (!(structure instanceof InstantConverter)) return;
        val player = event.getPlayer();

        User user = player.getBungeePlayer();
        val items = user.getItems();
        val ticket = itemManager.getItem("ticket");

        if (!items.containsKey(ticket)) {
            Anime.killboardMessage(player, "beeswarm.instantconverter.notenoughttickets");
            return;
        }

        if (convert(player)) {
            user.setCooldown(structure.getKey());
            user.changeItemAmount(ticket, -1);
        }
    }

    public boolean convert(Player player) {
        User user = player.getBungeePlayer();
        val pollen = user.getPollen();

        if (pollen == 0) {
            Anime.killboardMessage(player, "beeswarm.instantconverter.notenoughtpollen");
            return false;
        }

        user.setHoney(user.getHoney() +
                pollen * user.getStats().get(Stats.HONEY_PER_POLLEN));
        user.setPollen(0);

        return true;
    }
}
