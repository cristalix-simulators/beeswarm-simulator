package dev.matswuuu.beeswarm.mob.enemymob;

import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EntityEnemyMob extends EntityBuilderEnabler {

    EnemyMob enemyMob;

    protected EntityEnemyMob(EntityEnemyMobBuilder<?, ?> b) {
        super(b);
        this.enemyMob = b.enemyMob;

        a(enemyMob.getUuid()); // set unique id
        setSize(enemyMob.getWidth(), enemyMob.getHeight());
        setLocation(b.spawnLocation.getX(), b.spawnLocation.getY(), b.spawnLocation.getZ(), 0, 0);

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

}
