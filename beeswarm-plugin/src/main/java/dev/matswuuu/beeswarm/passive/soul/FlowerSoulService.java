package dev.matswuuu.beeswarm.passive.soul;

import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.passive.SoulAscenderData;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FlowerSoulService {

    public void addSoul(User gamePlayer, FlowerBlock flowerBlock) {
        if (flowerBlock.hasFlower()) return;

        var soulAbility = gamePlayer.<SoulAscenderData>getPassiveAbility(PassiveAbility.SOUL_ASCENDER);
        if (soulAbility == null) return;

        var maxSouls = gamePlayer.getStatMap().get(StatName.SOUL_COUNT).getValue();

    }

}
