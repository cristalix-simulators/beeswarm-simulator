package org.matswuuu.hive.bee.abilities.beamstorm;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.BeeSwarm;
import org.matswuuu.event.token.PlayerCollectTokenEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.abilities.goo.Glob;
import org.matswuuu.item.special.goo.GooManager;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BeamStormManager implements Listener {

    BeeSwarm beeSwarm;
    FieldManager fieldManager;
    BeeManager beeManager;

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
        if (!(event.getToken() instanceof BeamStorm)) return;

        val player = event.getPlayer();
        val field = fieldManager.getField(player);
        if (field == null) return;

        val amount = 15 + beeManager.getAverage(player);

        summonBeamStorm(player, field, amount);
        Bukkit.getScheduler().scheduleSyncDelayedTask(beeSwarm, () ->
                summonBeamStorm(player, field, amount), 20);
    }

    private void summonBeamStorm(Player player, Field field, long amount) {
        val outData = new ModTransfer();

        for (int i = 0; i < amount; i++) {
            val b = field.getRandomFlowerBlock();
            outData.writeInt(b.getX())
                    .writeInt(b.getY())
                    .writeInt(b.getZ());
        }

        outData.send("bss:beamstorm", player);
    }

}