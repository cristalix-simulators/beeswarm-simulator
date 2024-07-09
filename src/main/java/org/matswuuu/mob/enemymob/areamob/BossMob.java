package org.matswuuu.mob.enemymob.areamob;

import dev.matswuuu.util.boundingbox.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.utils.ProbabilityMap;
import org.matswuuu.utils.annotations.JsonCache;

@JsonCache(files = "bossMob")
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BossMob extends AreaMob {

    ProbabilityMap<String> amulets;

    public BossMob(String name, String localizedName, String description, int maxHealth, int damage, double speed,
                   float width, float height, int battlePoints, int respawnCooldown, int honeyReward,
                   ProbabilityMap<ItemReward> itemReward, boolean saveHealth, AxisAlignedBB area,
                   ProbabilityMap<String> amulets, double scale) {
        super(name, localizedName, description, maxHealth, damage, speed, width, height, battlePoints,
                respawnCooldown, honeyReward, itemReward, saveHealth, area, scale);
        this.amulets = amulets;
    }

}
