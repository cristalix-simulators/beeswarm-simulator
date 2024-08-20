package dev.matswuuu.beeswarm.mob.enemymob.ant.lawnmower;

import dev.matswuuu.beeswarm.mob.AbstractMob;
import dev.matswuuu.beeswarm.mob.enemymob.EntityEnemyMob;
import dev.matswuuu.beeswarm.utils.Location;
import lombok.experimental.SuperBuilder;

@SuperBuilder
public class Lawnmower extends AbstractMob<LawnmowerEntity> {

    @Override
    public LawnmowerEntity createEntity(org.bukkit.Location spawnLocation) {
        return null;
    }

}
