package org.matswuuu.mob.enemymob.event;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.field.Field;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.mob.enemymob.EnemyMob;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class EventMob extends EnemyMob {

    final Map<UUID, Integer> attackers = new HashMap<>();
    final Set<UUID> active = new HashSet<>();
    final boolean gifted = 5 <= new Random().nextInt(100);
    final Field field;

    int health;
    FlowerBlock targetLocation;

    public EventMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, int battlePoints, Field field) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height, battlePoints);
        this.health = maxHealth;
        this.field = field;
    }

}
