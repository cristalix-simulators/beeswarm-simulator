package org.matswuuu.mob.enemymob.event;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.mob.enemymob.EnemyMob;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class EventMob extends EnemyMob {
    String[] fields;

    public EventMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, String[] fields) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height);
        this.fields = fields;
    }
}
