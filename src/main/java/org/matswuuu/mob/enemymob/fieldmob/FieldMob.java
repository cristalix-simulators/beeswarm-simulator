package org.matswuuu.mob.enemymob.fieldmob;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.utils.ProbabilityMap;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class FieldMob extends EnemyMob {

    boolean saveHealth;
    int respawnCooldown;
    int honeyReward;
    ProbabilityMap<FieldMobItem> itemReward;

    @NonFinal
    Collection<Location> spawnArea;

    public FieldMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, boolean saveHealth, int respawnCooldown, int honeyReward,
                    int battlePoints, ProbabilityMap<FieldMobItem> itemReward) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height, battlePoints);
        this.saveHealth = saveHealth;
        this.respawnCooldown = respawnCooldown;
        this.honeyReward = honeyReward;
        this.itemReward = itemReward;
    }

    public FieldMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, boolean saveHealth, int respawnCooldown, int honeyReward,
                    int battlePointsReward, ProbabilityMap<FieldMobItem> itemReward, Collection<Location> spawnArea) {
        this(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height, saveHealth,
                respawnCooldown, honeyReward, battlePointsReward, itemReward);
        this.spawnArea = spawnArea;
    }

    public void restore() {
        timeCreated = 0;
        alive = false;
        if (!saveHealth)
            health = maxHealth;
    }

    public record FieldMobItem(String itemName, int min, int max) {
    }

}
