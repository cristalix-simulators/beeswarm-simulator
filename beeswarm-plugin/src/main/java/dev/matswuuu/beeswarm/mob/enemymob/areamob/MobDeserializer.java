package dev.matswuuu.beeswarm.mob.enemymob.areamob;

import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;

import java.util.Map;
import java.util.UUID;

public interface MobDeserializer {

    Map<UUID, EnemyMob> deserializeMobs();

}
