package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.deserializer.ProbabilityAmuletMapDeserializer;
import dev.matswuuu.beeswarm.entity.mob.enemy.reward.AmuletReward;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AreaMob extends EnemyMob {

    BoundingBox spawnArea;
    @JsonDeserialize(using = ProbabilityAmuletMapDeserializer.class)
    ProbabilityMap<AmuletReward> amulets;

}