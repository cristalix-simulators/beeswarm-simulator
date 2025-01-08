package dev.matswuuu.beeswarm.hive.bee.ability.beamstorm;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.PollenConversionService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.message.CursorMessageManager;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerCollectBeamStormTokenListener {

    PollenManager pollenManager;
    FieldService fieldService;
    BeeService beeService;
    CursorMessageManager cursorMessageManager;
    PollenConversionService pollenConversionService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BeamStorm> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var field = fieldService.getField(user);
        if (field == null) return;

        // todo: move bee name to constant
        var photonBee = beeService.getBee(user, "photon");
        var amount = token.getBaseAmount() + token.getPerLevel() * photonBee.getLevel();
        var gifted = photonBee.isGifted();

        summonBeamStorm(user, field, amount, gifted);
    }

    private void summonBeamStorm(User user, Field field, long amount, boolean gifted) {
        var args = new ArrayList<>();
        args.add("beam-storm");
        args.add(gifted);

        var userStatMap = user.getStatMap();
        var patches = userStatMap.getValue(StatName.PATCHES_COLLECT);
        var pollen = userStatMap.getValue(StatName.POLLEN_COLLECT) * patches * 2;

        var collectedPollen = 0D;
        var collectedHoney = 0D;

        var instantStat = user.getStatMap().get(StatName.INSTANT_CONVERSION);
        var previous = instantStat.getValue();
        if (gifted) instantStat.setValue(1);

        for (int i = 0; i < amount; i++) {
            var flowerBlock = field.getRandomFlowerBlock();
            var pollenAndHoney = pollenManager.collectPollen(user, flowerBlock, pollen);
            collectedPollen += pollenAndHoney[0];
            collectedHoney += pollenAndHoney[1];

            var location = flowerBlock.getLocation();
            Collections.addAll(args,
                    location.getBlockX(),
                    location.getBlockY(),
                    location.getBlockZ()
            );

            flowerBlock.decrease(Integer.MAX_VALUE);
        }

        if (gifted) instantStat.setValue(previous);

        ModTransferManager.get().send(
                ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE, user, args.toArray());
        cursorMessageManager.send(user, collectedPollen, collectedHoney);
    }

}