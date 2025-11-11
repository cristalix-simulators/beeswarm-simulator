package dev.matswuuu.beeswarm.passive.soul;

import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.passive.PassiveAbilityService;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FlowerSoulService {

    PassiveAbilityService passiveAbilityService;

    public void addSoul(User gamePlayer, FlowerBlock flowerBlock) {
        if (flowerBlock.hasFlower()) return;

        var soulAbility = gamePlayer.getPassiveAbility(PassiveAbility.SOUL_ASCENDER);
        if (soulAbility == null) return;

        var currentSouls = soulAbility.getCount();
        var maxSouls = gamePlayer.getStatMap().get(StatName.SOUL_COUNT).getValue();
        if (currentSouls + 1 >= maxSouls) return;

        soulAbility.setCount(currentSouls + 1);
        passiveAbilityService.updatePassive(gamePlayer, PassiveAbility.SOUL_ASCENDER);
    }

    public void ascendSouls(User gamePlayer) {
        var field = gamePlayer.getCurrentField();
        if (field != null) {
//            field.getArea()
        }
    }

}
