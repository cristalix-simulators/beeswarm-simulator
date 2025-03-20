package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.BedrockEntity;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.AreaMob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.block.Bed;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class BedrockEnemyEntity extends AreaMob implements BedrockEntity {

    String modelPath;
    double[] boundingBox;

    @Override
    public String getModelPath() {
        return modelPath;
    }

    @Override
    public double[] getBoundingBox() {
        return boundingBox;
    }

}
