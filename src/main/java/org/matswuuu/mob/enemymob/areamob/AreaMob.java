package org.matswuuu.mob.enemymob.areamob;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.World;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.utils.AxisAlignedBB;
import org.matswuuu.utils.ProbabilityMap;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AreaMob extends EnemyMob {

    AxisAlignedBB area;

    public AreaMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                   double speed, float width, float height, int battlePoints, int respawnCooldown, int honeyReward,
                   ProbabilityMap<ItemReward> itemReward, boolean saveHealth, AxisAlignedBB area) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height, battlePoints,
                respawnCooldown, honeyReward, itemReward, saveHealth);
        this.area = area.addMaxY(5);
    }

}
