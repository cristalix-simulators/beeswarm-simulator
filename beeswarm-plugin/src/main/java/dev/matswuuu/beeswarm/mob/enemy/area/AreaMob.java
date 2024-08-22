package dev.matswuuu.beeswarm.mob.enemy.area;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import dev.matswuuu.beeswarm.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.deserializer.BoundingBoxDeserializer;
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

    @JsonDeserialize(using = BoundingBoxDeserializer.class)
    BoundingBox spawnArea;

}
