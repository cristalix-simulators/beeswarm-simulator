package dev.matswuuu.beeswarm.entity.slime;

import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.spigotmc.SpigotConfig;

public class EntityGooSlime extends EntitySlime {

    public EntityGooSlime(GooSlime gooSlime,
                          Location spawnLocation,
                          Location midLocation) {
        super(WorldUtil.getNMSWorld(spawnLocation));

        this.moveController = new ControllerMoveGooSlime(this);
        midLocation = midLocation.clone().add(0, 2, 0);

        a(gooSlime.getUuid()); // Set unique id
        setSize(gooSlime.getSize(), true);
        setLocation(spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ(), 0, 0);

        goalSelector.a(4, new PathfinderGoalConstantMove(this, 1.15, 16, midLocation));
    }

    @Override
    public void r() {
    }

    @Override
    public void setSize(int i, boolean flag) {
        super.setSize(i, flag);
        getAttributeInstance(GenericAttributes.maxHealth).setValue(SpigotConfig.maxHealth);
    }

    // Disable damage
    @Override
    public void e(EntityLiving entityliving) {

    }

    // Die without splitting
    @Override
    public void die() {
        if (!this.dead) {
            this.dead = true;

            for (EntityTicking ticking : this.entityTicking) {
                ticking.onRemove();
            }
        }
    }

    static class ControllerMoveGooSlime extends ControllerMove {
        public float i;
        public int j;
        public final EntitySlime k;
        public boolean l;

        public ControllerMoveGooSlime(EntitySlime entityslime) {
            super(entityslime);
            this.k = entityslime;
            this.i = 180.0F * entityslime.yaw / (float) Math.PI;
        }

        public void a(float f, boolean flag) {
            this.i = f;
            this.l = flag;
        }

        public void a(double d0) {
            this.e = d0;
            this.h = Operation.MOVE_TO;
        }

        @Override
        public void a() {
            double var12 = this.b - this.entity.locX;
            double var13 = this.d - this.entity.locZ;
            float var9 = (float) (MathHelper.c(var13, var12) * (double) (180F / (float) Math.PI)) - 90.0F;
            this.entity.yaw = this.a(this.entity.yaw, var9, 90.0F);

            if (this.h != Operation.MOVE_TO) {
                this.withMove.setMoveForwarding(0.0F);
            } else {
                this.h = Operation.WAIT;
                if (this.entity.onGround) {
                    this.entity.k((float) (this.e * this.entity.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).getValue()));
                    if (this.j-- <= 0) {
                        this.j = this.k.df();
                        if (this.l) {
                            this.j /= 3;
                        }

                        this.k.getControllerJump().a();
                        if (this.k.dn()) {
                            this.k.a(this.k.dk(), this.k.cq(), ((this.k.getRandom().nextFloat() - this.k.getRandom().nextFloat()) * 0.2F + 1.0F) * 0.8F);
                        }
                    } else {
                        this.k.be = 0.0F;
                        this.k.bg = 0.0F;
                        this.entity.k(0.0F);
                    }
                } else {
                    this.entity.k((float) (this.e * this.entity.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).getValue()));
                }
            }

        }
    }

}
