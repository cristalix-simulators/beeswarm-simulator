package dev.matswuuu.beeswarm.structure.sproutsummoner;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.structure.Structure;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SproutSummonerStructure extends Structure {

    Map<Bee.Rarity, Integer> bees;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public SproutSummonerStructure(String id, Location location,
                                   Map<Bee.Rarity, Integer> bees) {
        super("sprout-summoner",
                id,
                I18N.BEESWARM_STRUCTURE_ANSWER_USE,
                location,
                TimeUnit.HOURS.toMillis(4)
        );
        this.bees = bees;
    }

}
