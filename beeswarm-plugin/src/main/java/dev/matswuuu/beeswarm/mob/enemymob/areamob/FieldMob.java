package dev.matswuuu.beeswarm.mob.enemymob.areamob;

import dev.matswuuu.beeswarm.utils.ProbabilityMap;
import dev.matswuuu.beeswarm.utils.annotations.JsonCache;
import dev.matswuuu.util.boundingbox.AxisAlignedBB;

@JsonCache(files = "fieldMob")
public class FieldMob extends AreaMob {

    public FieldMob(String name, String localizedName, String description, int maxHealth, int damage, double speed,
                    float width, float height, int battlePoints, int respawnCooldown, int honeyReward,
                    ProbabilityMap<ItemReward> itemReward, AxisAlignedBB area) {
        super(name, localizedName, description, maxHealth, damage, speed, width, height, battlePoints,
                respawnCooldown, honeyReward, itemReward, false, area, 1);
    }

}
