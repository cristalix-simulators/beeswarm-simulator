package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityTargetEvent;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EntityEnemyMob extends EntityMonster {

    protected EntityEnemyMob(EnemyMob enemyMob, Location spawnLocation) {
        super(WorldUtil.getNMSWorld(spawnLocation));

        var nbtTagCompound = getCustomNBT();
        nbtTagCompound.setString("bss-model", enemyMob.getModelPath());
        nbtTagCompound.setDouble("scale", enemyMob.getScale());
        nbtTagCompound.setBoolean("health-bar", true);

        nbtTagCompound.setString("bss-animation", "walk");

        a(enemyMob.getUuid()); // Set unique id
        setSize(enemyMob.getWidth(), enemyMob.getHeight());
        setLocation(spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ(), 0, 0);

        setCustomNameVisible(true);
        setCustomName(I18n.of(I18N.BEESWARM_MOB_DISPLAY_NAME, enemyMob.getLocalizedName(), enemyMob.getLevel()));
        getAttributeInstance(GenericAttributes.maxHealth).setValue(enemyMob.getMaxHealth());
        setHealth(enemyMob.getHealth());

        getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(enemyMob.getSpeed());
        getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).setValue(enemyMob.getDamage());
        getAttributeInstance(GenericAttributes.FOLLOW_RANGE).setValue(Double.MAX_VALUE);
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalFloat(this));
        goalSelector.a(1, new PathfinderGoalMeleeAttack(this, 1, false));
        goalSelector.a(5, new PathfinderGoalMoveTowardsRestriction(this, 1));
        goalSelector.a(8, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, Float.MAX_VALUE));
    }

    @Override
    public boolean setGoalTarget(EntityLiving entityliving,
                                 EntityTargetEvent.TargetReason reason,
                                 boolean fireEvent) {
        return false;
    }

    public void setTarget(Player target) {
        goalTarget = PlayerUtil.getEntity(target);
    }

}
