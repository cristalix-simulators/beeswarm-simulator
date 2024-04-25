package org.matswuuu.item.special.goo;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.item.PlayerActivateUsableItemEvent;
import org.matswuuu.event.item.RepeatableUsableItemActivatesEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class GooManager implements Listener {
    FieldManager fieldManager;

    @EventHandler
    public void onPlayerActivateUsableItem(PlayerActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof Gumdrops gumdrops)) return;

        val player = event.getPlayer();
        useGumdrops(player, gumdrops);
    }

    @EventHandler
    public void onRepeatableUsableItemActivates(RepeatableUsableItemActivatesEvent event) {
        if (!(event.getItem() instanceof Gumdrops gumdrops)) return;

        val player = event.getPlayer();
        useGumdrops(player, gumdrops, 3);
    }

    private void useGumdrops(Player player, Gumdrops gumdrops) {
        if (setGooArea(player, 3)) return;

        User user = player.getBungeePlayer();
        user.changeItemAmount(gumdrops, -1);
    }

    public boolean setGooArea(Player player, int radius) {
        if (fieldManager.isPlayerOnField(player)) return true;

        val loc = player.getLocation().clone().subtract(0, 1, 0);
        val pos1 = loc.clone().add(radius, 0, radius);
        val pos2 = loc.clone().add(-radius, 0, -radius);

        val blocks = Utils.getVolume(pos1, pos2);
        blocks.removeFirst();
        blocks.remove(radius * 2 - 1);
        blocks.removeLast();
        blocks.remove(blocks.size() - radius * 2);

        for (val l : blocks)
            setGoo(l);

        return false;
    }

    public void setGoo(Location loc) {
        val fb = fieldManager.getFlowerBlock(loc.getBlock());
        if (fb != null) fb.setGoo();
    }

}
