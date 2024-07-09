package org.matswuuu.hive.bee.ability.beamstorm;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldService;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserService;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BeamStormManager implements Listener {

    BeeSwarmPlugin beeSwarm;
    UserService userService;
    FieldService fieldService;
    BeeService beeService;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof BeamStorm)) return;

        var user = event.getUser();
        var field = fieldService.getField(user);
        if (field == null) return;

        var amount = 15 + beeService.getAverage(user);
        var gifted = beeService.getBee(user, "photon").isGifted();

        summonBeamStorm(user, field, amount, gifted);
        Bukkit.getScheduler().scheduleSyncDelayedTask(beeSwarm, () ->
                summonBeamStorm(user, field, amount, gifted), 15);
    }

    private void summonBeamStorm(User user, Field field, long amount, boolean gifted) {
        var outData = new AdvancedModTransfer().writeBoolean(gifted);

        for (int i = 0; i < amount; i++) {
            var fb = field.getRandomFlowerBlock();

            userService.collectPollen(user, fb, 10);

            var location = fb.getLocation();
            outData.writeInt(location.getBlockX())
                    .writeInt(location.getBlockY())
                    .writeInt(location.getBlockZ());
        }

        outData.send("bss:beamstorm", user);
    }

}