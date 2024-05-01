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
import org.matswuuu.event.token.UserCollectsTokenEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.UserModTransfer;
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
    public void onPlayerCollectToken(UserCollectsTokenEvent event) {
        if (!(event.getToken() instanceof BeamStorm)) return;

        val user = event.getUser();
        val field = fieldManager.getField(user);
        if (field == null) return;

        val amount = 15 + beeManager.getAverage(user);
        val gifted = beeManager.getBee(user, "photon").isGifted();

        summonBeamStorm(user, field, amount, gifted);
        Bukkit.getScheduler().scheduleSyncDelayedTask(beeSwarm, () ->
                summonBeamStorm(user, field, amount, gifted), 15);
    }

    private void summonBeamStorm(User user, Field field, long amount, boolean gifted) {
        val outData = new UserModTransfer().writeBoolean(gifted);

        for (int i = 0; i < amount; i++) {
            val fb = field.getRandomFlowerBlock();

            fieldManager.addPollen(user, fb, 10);

            outData.writeInt(fb.getX())
                    .writeInt(fb.getY())
                    .writeInt(fb.getZ());
        }

        outData.send("bss:beamstorm", user);
    }

}