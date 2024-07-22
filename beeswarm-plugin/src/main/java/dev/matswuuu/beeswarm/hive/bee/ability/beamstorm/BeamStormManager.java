package dev.matswuuu.beeswarm.hive.bee.ability.beamstorm;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.user.UserService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import dev.matswuuu.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BeamStormManager implements Listener {

    SchedulerService schedulerService;
    UserService userService;
    FieldService fieldService;
    BeeService beeService;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof BeamStorm)) return;

        var user = event.getGamePlayer();
        var field = fieldService.getField(user);
        if (field == null) return;

        var amount = 15 + beeService.getAverage(user);
        var gifted = beeService.getBee(user, "photon").isGifted();

        summonBeamStorm(user, field, amount, gifted);
        schedulerService.scheduleSyncDelayedTask(() ->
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