package org.matswuuu.mob.enemymob.areamob;

import org.matswuuu.mob.enemymob.EnemyMob;

import java.util.Map;
import java.util.UUID;

public interface MobDeserializer {

    Map<UUID, EnemyMob> deserializeMobs();

}
