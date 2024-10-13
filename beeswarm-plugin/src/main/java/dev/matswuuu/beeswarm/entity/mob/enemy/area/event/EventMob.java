package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.AreaMob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;

import java.util.*;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class EventMob extends AreaMob {

    Map<UUID, Integer> attackers = new HashMap<>();
    boolean gifted = 5 <= new Random().nextInt(100);
    Field field;
    UUID found;

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation) {
        entity = new EntityEventMob(this, spawnLocation);
        spawnEntity(spawnLocation);
        return entity;
    }

    public void addAttackerDamage(UUID uuid, int damage) {
        attackers.merge(uuid, damage, Integer::sum);
    }

}
