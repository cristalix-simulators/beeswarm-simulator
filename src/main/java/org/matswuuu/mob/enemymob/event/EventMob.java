package org.matswuuu.mob.enemymob.event;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.field.Field;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.mob.enemymob.EnemyMob;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class EventMob extends EnemyMob {
    int health;
    Field field;
    FlowerBlock targetLocation;

    public EventMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height);
        this.health = maxHealth;
    }
}
