package dev.matswuuu.beeswarm;

import net.minecraft.server.v1_12_R1.*;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityTargetEvent;

import javax.annotation.Nullable;
import java.util.Calendar;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class Mob extends EntityMonster {

    public static final IAttribute a = (new AttributeRanged(null, "zombie.spawnReinforcements", 0.0, 0.0, 1.0)).a("Spawn Reinforcements Chance");
    public static final DataWatcherObject<Boolean> bx;
    public static final DataWatcherObject<Integer> by;
    public static final DataWatcherObject<Boolean> bz;

    static {
        bx = DataWatcher.a(EntityZombie.class, DataWatcherRegistry.h);
        by = DataWatcher.a(EntityZombie.class, DataWatcherRegistry.b);
        bz = DataWatcher.a(EntityZombie.class, DataWatcherRegistry.h);
    }

    public final PathfinderGoalBreakDoor bA;
    public boolean bB;
    public float bC;
    public float bD;

    public Mob(World world) {
        super(((CraftWorld) world).getHandle());
        this.bA = new PathfinderGoalBreakDoor(this);
        this.bC = -1.0F;
        this.setSize(5, 5);
        id = -new Random(100_000).nextInt();
    }

    public void r() {
        this.goalSelector.a(0, new PathfinderGoalFloat(this));
        this.goalSelector.a(2, new PathfinderGoalZombieAttack(this, 1.0, false));
        this.goalSelector.a(5, new PathfinderGoalMoveTowardsRestriction(this, 1.0));
        this.goalSelector.a(7, new PathfinderGoalRandomStrollLand(this, 1.0));
        this.goalSelector.a(8, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 8.0F));
        this.goalSelector.a(8, new PathfinderGoalRandomLookaround(this));
    }

//    public void do_() {
//        this.goalSelector.a(6, new PathfinderGoalMoveThroughVillage(this, 1.0, false));
//        this.targetSelector.a(1, new PathfinderGoalHurtByTarget(this, true, EntityPigZombie.class));
//        this.targetSelector.a(2, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
//        if (this.world.spigotConfig.zombieAggressiveTowardsVillager) {
//            this.targetSelector.a(3, new PathfinderGoalNearestAttackableTarget(this, EntityVillager.class, false));
//        }
//
//        this.targetSelector.a(3, new PathfinderGoalNearestAttackableTarget(this, EntityIronGolem.class, true));
//    }

    public void initAttributes() {
        super.initAttributes();
        this.getAttributeInstance(GenericAttributes.FOLLOW_RANGE).setValue(35.0);
        this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.23000000417232513);
        this.getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).setValue(3.0);
        this.getAttributeInstance(GenericAttributes.h).setValue(2.0);
        this.getAttributeMap().b(a).setValue(this.random.nextDouble() * 0.10000000149011612);
    }

    public void i() {
        super.i();
        this.getDataWatcher().register(bx, false);
        this.getDataWatcher().register(by, 0);
        this.getDataWatcher().register(bz, false);
    }

    public void a(boolean flag) {
        this.getDataWatcher().set(bz, flag);
    }

    public void p(boolean flag) {
        if (this.bB != flag) {
            this.bB = flag;
            ((Navigation) this.getNavigation()).a(flag);
            if (flag) {
                this.goalSelector.a(1, this.bA);
            } else {
                this.goalSelector.a(this.bA);
            }
        }

    }

    public int getExpValue(EntityHuman entityhuman) {
        if (this.isBaby()) {
            this.b_ = (int) ((float) this.b_ * 2.5F);
        }

        return super.getExpValue(entityhuman);
    }

    public void a(DataWatcherObject<?> datawatcherobject) {
        if (bx.equals(datawatcherobject)) {
            this.r(this.isBaby());
        }

        super.a(datawatcherobject);
    }

    public void n() {
        if (this.world.D() && !this.world.isClientSide && !this.isBaby() && this.p()) {
            float f = this.aw();
            if (f > 0.5F && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && this.world.h(new BlockPosition(this.locX, this.locY + (double) this.getHeadHeight(), this.locZ))) {
                boolean flag = true;
                ItemStack itemstack = this.getEquipment(EnumItemSlot.HEAD);
                if (!itemstack.isEmpty()) {
                    if (itemstack.f()) {
                        itemstack.setData(itemstack.i() + this.random.nextInt(2));
                        if (itemstack.i() >= itemstack.k()) {
                            this.b(itemstack);
                            this.setSlot(EnumItemSlot.HEAD, ItemStack.a);
                        }
                    }

                    flag = false;
                }

                if (flag) {
                    EntityCombustEvent event = new EntityCombustEvent(this.getBukkitEntity(), 8);
                    this.world.getServer().getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.setOnFire(event.getDuration());
                    }
                }
            }
        }

        super.n();
    }

    public boolean p() {
        return true;
    }

    public boolean damageEntity(DamageSource damagesource, float f) {
        if (super.damageEntity(damagesource, f)) {
            EntityLiving entityliving = this.getGoalTarget();
            if (entityliving == null && damagesource.getEntity() instanceof EntityLiving) {
                entityliving = (EntityLiving) damagesource.getEntity();
            }

            if (entityliving != null && this.world.getDifficulty() == EnumDifficulty.HARD && (double) this.random.nextFloat() < this.getAttributeInstance(a).getValue() && this.world.getGameRules().getBoolean("doMobSpawning")) {
                int i = MathHelper.floor(this.locX);
                int j = MathHelper.floor(this.locY);
                int k = MathHelper.floor(this.locZ);
                EntityZombie entityzombie = new EntityZombie(this.world);

                for (int l = 0; l < 50; ++l) {
                    int i1 = i + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int j1 = j + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int k1 = k + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    if (this.world.getType(new BlockPosition(i1, j1 - 1, k1)).q() && !this.world.isLightLevel(new BlockPosition(i1, j1, k1), 10)) {
                        entityzombie.setPosition(i1, j1, k1);
                        if (!this.world.isPlayerNearby(i1, j1, k1, 7.0) && this.world.a(entityzombie.getBoundingBox(), entityzombie) && this.world.getCubes(entityzombie, entityzombie.getBoundingBox()).isEmpty() && !this.world.containsLiquid(entityzombie.getBoundingBox())) {
                            this.world.addEntity(entityzombie, CreatureSpawnEvent.SpawnReason.REINFORCEMENTS);
                            entityzombie.setGoalTarget(entityliving, EntityTargetEvent.TargetReason.REINFORCEMENT_TARGET, true);
                            entityzombie.prepare(this.world.D(new BlockPosition(entityzombie)), null);
                            this.getAttributeInstance(a).b(new AttributeModifier("Zombie reinforcement caller charge", -0.05000000074505806, 0));
                            entityzombie.getAttributeInstance(a).b(new AttributeModifier("Zombie reinforcement callee charge", -0.05000000074505806, 0));
                            break;
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public float getHeadHeight() {
        float f = 1.74F;
        if (this.isBaby()) {
            f = (float) ((double) f - 0.81);
        }

        return f;
    }

    public void r(boolean flag) {
        this.a(flag ? 0.5F : 1.0F);
    }

    public final void setSize(float f, float f1) {
        boolean flag = this.bC > 0.0F && this.bD > 0.0F;
        this.bC = f;
        this.bD = f1;
        if (!flag) {
            this.a(1.0F);
        }

    }

    public final void a(float f) {
        super.setSize(this.bC * f, this.bD * f);
    }

    public double aF() {
        return this.isBaby() ? 0.0 : -0.45;
    }

    public void die(DamageSource damagesource) {
        super.die(damagesource);
    }

}
