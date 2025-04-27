package dev.matswuuu.beeswarm.entity.mob.celebration.easter;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.pathfinder.PathfinderGoalRandomMovement;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.event.CraftEventFactory;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityTargetEvent;

public class EntityEasterBunny extends EntityRabbit {

    protected EntityEasterBunny(Location spawnLocation) {
        super(WorldUtil.getNMSWorld(spawnLocation));
        setLocation(spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ(), 0, 0);
        goalSelector.a(4, new PathfinderGoalRandomMovement(this, 1.3, 128, spawnLocation));
    }

    @Override
    public void r() {
        goalSelector.a(1, new PathfinderGoalFloat(this));
        goalSelector.a(11, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 10.0F));
    }

}
