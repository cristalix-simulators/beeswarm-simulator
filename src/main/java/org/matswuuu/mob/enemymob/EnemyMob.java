package org.matswuuu.mob.enemymob;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.mob.AbstractMob;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class EnemyMob extends AbstractMob {

    final int maxHealth;
    final int damage;
    final int battlePoints;

    int health;
    long timeCreated = 0;
    boolean alive;

    public EnemyMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, int battlePoints) {
        super(name, localizedName, description, despawnRadius, speed, width, height);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.damage = damage;
        this.battlePoints = battlePoints;
    }

}

