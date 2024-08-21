package dev.matswuuu.beeswarm.mob.enemymob;

import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.potion.PotionEffectType;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EntityEnemyMob extends EntityMonster {

    protected EntityEnemyMob(EnemyMob enemyMob, Location spawnLocation) {
        super(WorldUtil.getNMSWorld(spawnLocation));

        hide();
        a(enemyMob.getUuid()); // set unique id
        setSize(enemyMob.getWidth(), enemyMob.getHeight());
        setLocation(spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ(), 0, 0);

        setCustomNameVisible(true);
        setCustomName(I18n.of("beeswarm.mob.display-name", enemyMob.getLocalizedName(), enemyMob.getLevel()));
        getAttributeInstance(GenericAttributes.maxHealth).setValue(enemyMob.getMaxHealth());
        setHealth(enemyMob.getHealth());

        getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(enemyMob.getSpeed());
        getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).setValue(enemyMob.getDamage());
        getAttributeInstance(GenericAttributes.FOLLOW_RANGE).setValue(Double.MAX_VALUE);
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalMeleeAttack(this, 1, false));
        goalSelector.a(1, new PathfinderGoalFloat(this));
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

    private void hide() {
        var effect = new MobEffect(
                MobEffectList.fromId(PotionEffectType.INVISIBILITY.id),
                Integer.MAX_VALUE,
                1,
                false,
                false
        );
        addEffect(effect);
    }

}
