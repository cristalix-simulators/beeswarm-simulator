package dev.matswuuu.beeswarm.service.structure.sproutsummoner;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.sprout.SproutName;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutSummonerService {

    FieldService fieldService;
    SproutService sproutService;

    private Map<Bee.Rarity, Integer> getBees(User gamePlayer) {
        var bees = new EnumMap<Bee.Rarity, Integer>(Bee.Rarity.class);
        for (var bee : gamePlayer.getBees()) {
            if (bee == null) continue;
            bees.merge(bee.getBeeType().rarity(), 1, Integer::sum);
        }
        return bees;
    }

    private void spawnSprout(User gamePlayer) {
        var sproutName = RandomUtil.getRandomElement(List.of(
                SproutName.RARE_SPROUT,
                SproutName.EPIC_SPROUT,
                SproutName.LEGENDARY_SPROUT,
                SproutName.EMERALD_SPROUT,
                SproutName.GUMMY_SPROUT
        ));
        var beesAmount = ObjectUtils.countNotNull(gamePlayer.getBees());
        var field = fieldService.getRandomField(Field.FieldColor.ANY, beesAmount);
        sproutService.spawnSprout(sproutName, gamePlayer, field);
    }

    public boolean summon(User gamePlayer, Map<Bee.Rarity, Integer> requiredBees) {
        var bees = getBees(gamePlayer);

        for (var e : requiredBees.entrySet()) {
            var rarity = e.getKey();
            var required = requiredBees.getOrDefault(rarity, 0);
            var has = bees.getOrDefault(rarity, 0);
            if (required > has) {
                // todo: Send message
                return false;
            }
        }

        spawnSprout(gamePlayer);
        return true;
    }

}
