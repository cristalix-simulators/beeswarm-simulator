package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee;

import com.google.common.collect.Lists;
import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.entity.pathfinder.PathfinderGoalRandomMovement;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.event.CraftEventFactory;
import org.bukkit.entity.EntityType;

public class EntityRogueViciousBee extends EntityEnemyMob {

    public EntityRogueViciousBee(RogueViciousBee enemyMob,
                                 Location areaMid,
                                 Location spawnLocation) {
        super(enemyMob, spawnLocation);

        setLocation(spawnLocation.getX(), spawnLocation.getY() + 2, spawnLocation.getZ(), 0, 0);
        getAttributeMap().b(GenericAttributes.e);
        getAttributeInstance(GenericAttributes.e).setValue(1.15);

        moveController = new ControllerMoveFlying(this);
        goalSelector.a(4, new PathfinderGoalRandomMovement(this, 1.15, 128, areaMid.clone().add(0, 2, 0)));
    }

    @Override
    protected void initNbt(EnemyMob enemyMob) {
        super.initNbt(enemyMob);
        var nbt = getCustomNBT();
        nbt.setInt(NBTKey.ENTITY_ID, EntityType.ARMOR_STAND.typeId);
    }

    @Override
    public NavigationAbstract b(World world) {
        var navigationflying = new NavigationFlying(this, world);
        navigationflying.a(false);
        navigationflying.c(true);
        navigationflying.b(true);
        return navigationflying;
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalFloat(this));
        goalSelector.a(5, new PathfinderGoalRandomLookaround(this));
    }

}
