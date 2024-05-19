package org.matswuuu.mob.enemymob.areamob;

import org.bukkit.Location;
import org.matswuuu.utils.AxisAlignedBB;
import org.matswuuu.utils.ProbabilityMap;

import java.util.List;

public final class FieldMob extends AreaMob {

    public FieldMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, int battlePoints, int respawnCooldown, int honeyReward,
                    ProbabilityMap<ItemReward> itemReward, AxisAlignedBB area) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height, battlePoints,
                respawnCooldown, honeyReward, itemReward, false, area);
    }

}
