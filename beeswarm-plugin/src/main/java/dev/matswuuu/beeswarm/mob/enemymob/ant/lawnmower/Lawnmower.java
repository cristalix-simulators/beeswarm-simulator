package dev.matswuuu.beeswarm.mob.enemymob.ant.lawnmower;

import dev.matswuuu.beeswarm.mob.AbstractMob;
import lombok.experimental.SuperBuilder;

@SuperBuilder
public class Lawnmower extends AbstractMob<LawnmowerEntity> {

    @Override
    public LawnmowerEntity createEntity(org.bukkit.Location spawnLocation) {
        return null;
    }

}
