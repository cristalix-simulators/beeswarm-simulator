package org.matswuuu.mob.enemymob.event;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.field.Field;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.mob.enemymob.EnemyMob;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class EventMob extends EnemyMob {
    final Map<UUID, Integer> attackers = new HashMap<>();
    final boolean gifted = 5 <= new Random().nextInt(100);

    int health;
    Field field;
    FlowerBlock targetLocation;

    public EventMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height);
        this.health = maxHealth;
    }
}
