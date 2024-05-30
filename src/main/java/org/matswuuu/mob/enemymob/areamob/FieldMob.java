package org.matswuuu.mob.enemymob.areamob;

import org.matswuuu.utils.AxisAlignedBB;
import org.matswuuu.utils.ProbabilityMap;
import org.matswuuu.utils.annotations.JsonCache;

@JsonCache(files = "fieldMob")
public final class FieldMob extends AreaMob {

    public FieldMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, int battlePoints, int respawnCooldown, int honeyReward,
                    ProbabilityMap<ItemReward> itemReward, AxisAlignedBB area) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height, battlePoints,
                respawnCooldown, honeyReward, itemReward, false, area);
    }

}
