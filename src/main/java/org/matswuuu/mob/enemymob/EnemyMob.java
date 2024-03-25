package org.matswuuu.mob.enemymob;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.mob.AbstractMob;

import java.util.Collection;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class EnemyMob extends AbstractMob {
    final int maxHealth;
    final int damage;
    final int despawnRadius;
    final double speed;
    final float width;
    final float height;
    final int respawnCooldown;
    final int honeyReward;
    final int battlePointsReward;
    final Map<String, Integer> itemReward;
    int health;

    Collection<Location> spawnArea;
    long timeCreated = 0;
    boolean alive;

    public EnemyMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, int respawnCooldown, int honeyReward, int battlePointsReward, Map<String, Integer> itemReward) {
        super(name, localizedName, description);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.damage = damage;
        this.despawnRadius = despawnRadius;
        this.speed = speed;
        this.width = width;
        this.height = height;
        this.respawnCooldown = respawnCooldown;
        this.honeyReward = honeyReward;
        this.battlePointsReward = battlePointsReward;
        this.itemReward = itemReward;
    }
}

