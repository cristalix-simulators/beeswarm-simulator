package dev.matswuuu.beeswarm.service.structure.sproutsummoner;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.sprout.SproutName;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutSummonerService {

    FieldService fieldService;
    SproutService sproutService;

    public void summon(User gamePlayer) {
        var sproutName = new ProbabilityMap.Builder<String>()
                .put(0.5, SproutName.RARE_SPROUT)
                .put(0.3, SproutName.EPIC_SPROUT)
                .put(0.2, SproutName.LEGENDARY_SPROUT)
                .put(0.1, SproutName.EMERALD_SPROUT)
                .put(0.25, SproutName.GUMMY_SPROUT)
                .build().get();
        var beesAmount = gamePlayer.getBees().getAmount();
        var field = fieldService.getRandomField(Field.FieldColor.ANY, beesAmount);
        sproutService.spawnSprout(sproutName, gamePlayer, field);
    }

}
