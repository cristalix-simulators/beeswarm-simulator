package dev.matswuuu.beeswarm.hive.bee.ability.beamstorm;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerCollectBeamStormTokenListener {

    SchedulerService schedulerService;
    PollenManager pollenManager;
    FieldService fieldService;
    BeeService beeService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BeamStorm> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var field = fieldService.getField(user);
        if (field == null) return;

        var amount = token.getBaseAmount() + beeService.getAverage(user);
        var gifted = beeService.getBee(user, "photon").isGifted();

        summonBeamStorm(user, field, amount, gifted);
        schedulerService.scheduleSyncDelayedTask(() ->
                summonBeamStorm(user, field, amount, gifted), 15);
    }

    private void summonBeamStorm(User user, Field field, long amount, boolean gifted) {
        var args = new ArrayList<>();
        args.add(gifted);

        for (int i = 0; i < amount; i++) {
            var fb = field.getRandomFlowerBlock();
            pollenManager.collectPollen(user, fb, gifted ? 15 : 10);

            var location = fb.getLocation();
            Collections.addAll(args,
                    location.getBlockX(),
                    location.getBlockY(),
                    location.getBlockZ()
            );
        }

        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_TOKEN_BEAM_STORM, user, args.toArray());
    }

}