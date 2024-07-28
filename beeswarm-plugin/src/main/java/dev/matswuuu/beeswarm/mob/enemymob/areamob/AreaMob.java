package dev.matswuuu.beeswarm.mob.enemymob.areamob;

import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import dev.matswuuu.sprukkit.library.util.boundingbox.CylinderBB;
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

    public static abstract class AreaMobBuilder<C extends AreaMob, B extends AreaMobBuilder<C, B>>
            extends EnemyMobBuilder<C, B>{

        public B spawnArea(BoundingBox spawnArea) {
            this.spawnArea = spawnArea instanceof AxisAlignedBB aabb ?
                    aabb.addMaxY(5) : ((CylinderBB) spawnArea).addHeight(5);
            return this.self();
        }

    }

}
