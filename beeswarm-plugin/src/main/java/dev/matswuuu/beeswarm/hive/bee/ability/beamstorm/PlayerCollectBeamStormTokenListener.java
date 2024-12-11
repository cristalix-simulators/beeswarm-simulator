package dev.matswuuu.beeswarm.hive.bee.ability.beamstorm;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.message.CursorMessageManager;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerCollectBeamStormTokenListener {

    PollenManager pollenManager;
    FieldService fieldService;
    BeeService beeService;
    CursorMessageManager cursorMessageManager;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BeamStorm> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var field = fieldService.getField(user);
        if (field == null) return;

        var amount = token.getBaseAmount() + beeService.getAverage(user);
        var gifted = beeService.getBee(user, "photon").isGifted();

        var times = RandomUtils.nextInt(3, 6);
        for (int i = 0; i < times; i++)
            summonBeamStorm(user, field, amount, gifted);
    }

    private void summonBeamStorm(User user, Field field, long amount, boolean gifted) {
        var args = new ArrayList<>();
        args.add("beam-storm");
        args.add(gifted);

        var collectedPollen = 0D;
        var collectedHoney = 0D;
        for (int i = 0; i < amount; i++) {
            var fb = field.getRandomFlowerBlock();
            var pollenAndHoney = pollenManager.collectPollen(user, fb, gifted ? 25 : 15);
            collectedPollen += pollenAndHoney[0];
            collectedHoney += pollenAndHoney[1];

            var location = fb.getLocation();
            Collections.addAll(args,
                    location.getBlockX(),
                    location.getBlockY(),
                    location.getBlockZ()
            );
        }

        ModTransferManager.get().send(
                ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE, user, args.toArray());
        cursorMessageManager.send(user, collectedPollen, collectedHoney);
    }

}