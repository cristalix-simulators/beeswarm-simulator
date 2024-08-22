package dev.matswuuu.beeswarm.mob.enemy.ant.lawnmower;

import dev.matswuuu.beeswarm.mob.AbstractMob;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class Lawnmower extends AbstractMob<LawnmowerEntity> {

    @Override
    public LawnmowerEntity createEntity(org.bukkit.Location spawnLocation) {
        return null;
    }

}
