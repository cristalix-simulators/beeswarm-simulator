package dev.matswuuu.beeswarm.bee.ability.listener.beamstorm;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.hive.bee.ability.beamstorm.BeamStorm;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.user.Calculation;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.PollenSource;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectBeamStormTokenListener {

    PollenManager pollenManager;
    FieldService fieldService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BeamStorm> event) {
        var gamePlayer = event.getGamePlayer();
        var bee = event.getBee();
        var token = event.getToken();
        var field = fieldService.getField(gamePlayer);
        if (field == null) return;

        var amount = token.getBaseAmount() + token.getPerLevel() * bee.getLevel();
        var gifted = bee.isGifted();


        var args = new ArrayList<>();
        args.add("beam-storm");
        args.add(gifted);

        var userStatMap = gamePlayer.getStatMap();
        var patches = userStatMap.getValue(StatName.PATCHES_COLLECT);
        var pollen = userStatMap.getValue(StatName.POLLEN_COLLECT) * patches;

        var flowerBlocks = new HashSet<FlowerBlock>();
        for (int i = 0; i < amount; i++) {
            var flowerBlock = field.getRandomFlowerBlock();
            flowerBlocks.add(flowerBlock);

            var location = flowerBlock.getLocation();
            Collections.addAll(args,
                    location.getBlockX(),
                    location.getBlockY(),
                    location.getBlockZ()
            );
        }

        var calculation = new Calculation();
        calculation.setFunction(_ -> (double) pollen);
        calculation.setFlowerDecrease(Integer.MAX_VALUE);
        if (gifted) {
            calculation.setStats(Map.of(StatName.INSTANT_CONVERSION, 1F));
        }
        pollenManager.collectPollen(
                gamePlayer,
                flowerBlocks,
                calculation,
                bee,
                token
        );

        ModTransferManager.get().send(
                MessageChannel.HIVE_BEE_ABILITY_ACTIVATE, gamePlayer, args.toArray());
    }

}