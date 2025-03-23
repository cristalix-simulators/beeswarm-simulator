package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.BedrockEntity;
import dev.matswuuu.beeswarm.entity.TexturedEntity;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.AreaMob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.entity.EntityType;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class TexturedEnemyEntity extends AreaMob implements TexturedEntity {

    String texturePath;
    double[] boundingBox;

    @Override
    public String getTexturePath() {
        return texturePath;
    }

    @Override
    public double[] getBoundingBox() {
        return boundingBox;
    }

}
