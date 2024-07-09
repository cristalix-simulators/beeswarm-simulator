package org.matswuuu.mob.enemymob.areamob;

import dev.matswuuu.util.boundingbox.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.utils.ProbabilityMap;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AreaMob extends EnemyMob {

    AxisAlignedBB area;

    public AreaMob(String name, String localizedName, String description, int maxHealth, int damage, double speed,
                   float width, float height, int battlePoints, int respawnCooldown, int honeyReward,
                   ProbabilityMap<ItemReward> itemReward, boolean saveHealth, AxisAlignedBB area, double scale) {
        super(name, localizedName, description, maxHealth, damage, speed, width, height, battlePoints,
                respawnCooldown, honeyReward, itemReward, saveHealth, scale);
        this.area = area.addMaxY(5);
    }

}
