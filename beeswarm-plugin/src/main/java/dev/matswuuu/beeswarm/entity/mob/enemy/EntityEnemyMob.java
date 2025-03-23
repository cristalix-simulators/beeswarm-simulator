package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.BedrockEntity;
import dev.matswuuu.beeswarm.entity.BoundingBoxEntity;
import dev.matswuuu.beeswarm.entity.TexturedEntity;
import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityTargetEvent;

import java.util.Arrays;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EntityEnemyMob extends EntityMonster {

    protected EntityEnemyMob(EnemyMob enemyMob, Location spawnLocation) {
        super(WorldUtil.getNMSWorld(spawnLocation));

        initNbt(enemyMob);

        a(enemyMob.getUuid()); // Set unique id
        setSize(enemyMob.getWidth(), enemyMob.getHeight());
        setLocation(spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ(), 0, 0);

//        setCustomNameVisible(false);
//        setCustomName(I18n.of(I18N.BEESWARM_MOB_DISPLAY_NAME, enemyMob.getLocalizedName(), enemyMob.getLevel()));
        getAttributeInstance(GenericAttributes.maxHealth).setValue(enemyMob.getMaxHealth());
        setHealth(enemyMob.getHealth());

        getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(enemyMob.getSpeed());
        getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).setValue(enemyMob.getDamage());
        getAttributeInstance(GenericAttributes.FOLLOW_RANGE).setValue(Double.MAX_VALUE);
    }

    private void initNbt(EnemyMob enemyMob) {
        var nbt = getCustomNBT();
        nbt.setDouble(NBTKey.SCALE, enemyMob.getScale());
        nbt.setBoolean(NBTKey.ENEMY, true);
        nbt.setBoolean(NBTKey.TARGET, true);
        nbt.setString(NBTKey.NAME, I18n.of(I18N.BEESWARM_MOB_DISPLAY_NAME, enemyMob.getLocalizedName(), enemyMob.getLevel()));

        if (enemyMob instanceof BoundingBoxEntity boundingBoxEntity) {
            var bb = boundingBoxEntity.getBoundingBox();
            if (bb != null) {
                nbt.setDouble(NBTKey.BOUNDING_BOX_X_MIN, bb[0]);
                nbt.setDouble(NBTKey.BOUNDING_BOX_Y_MIN, bb[1]);
                nbt.setDouble(NBTKey.BOUNDING_BOX_Z_MIN, bb[2]);
                nbt.setDouble(NBTKey.BOUNDING_BOX_X_MAX, bb[3]);
                nbt.setDouble(NBTKey.BOUNDING_BOX_Y_MAX, bb[4]);
                nbt.setDouble(NBTKey.BOUNDING_BOX_Z_MAX, bb[5]);
            }
        }
        if (enemyMob instanceof BedrockEntity bedrockEntity) {
            nbt.setString(NBTKey.MODEL, bedrockEntity.getModelPath());
            nbt.setString(NBTKey.ANIMATION, "walk");
        }
        if (enemyMob instanceof TexturedEntity texturedEntity) {
            nbt.setString(NBTKey.TEXTURE, texturedEntity.getTexturePath());
        }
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
