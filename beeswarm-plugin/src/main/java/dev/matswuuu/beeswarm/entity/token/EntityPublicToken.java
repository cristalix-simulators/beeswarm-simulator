package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.sprukkit.library.util.WorldUtil;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EntityPublicToken extends EntityItem {

    boolean canRotate = true;

    public EntityPublicToken(Location spawnLocation, ItemStack texture) {
        super(WorldUtil.getNMSWorld(spawnLocation),
                spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ(),
                CraftItemStack.asNMSCopy(texture)
        );
        canMobPickup = false;
    }

    @Override
    public void B_() {
        var elapsedTicks = MinecraftServer.currentTick - lastTick;
        if (pickupDelay != 32767) pickupDelay -= elapsedTicks;

        pickupDelay = Math.max(0, pickupDelay);
        lastTick = MinecraftServer.currentTick;
        if (!canRotate) return;

        if (!inWater && onGround && (MinecraftServer.currentTick + getId()) % 60 != 0) return;

        lastX = locX;
        lastY = locY;
        lastZ = locZ;
        var d0 = motX;
        var d1 = motY;
        var d2 = motZ;
        if (!isNoGravity()) motY -= 0.03999999910593033;

        noclip = i(locX, (getBoundingBox().b + getBoundingBox().e) / 2D, locZ);

        move(EnumMoveType.SELF, motX, motY, motZ);
        var flag = (int) lastX != (int) locX || (int) lastY != (int) locY || (int) lastZ != (int) locZ;

        if (flag || ticksLived % 25 == 0) {
            var position = BlockPosition.fromPool(this);
            Throwable var10 = null;

            try {
                if (world.getType(position).getMaterial() == Material.LAVA) {
                    motY = 0.20000000298023224;
                    motX = (random.nextFloat() - random.nextFloat()) * 0.2F;
                    motZ = (random.nextFloat() - random.nextFloat()) * 0.2F;
                    a(SoundEffects.bR, 0.4F, 2.0F + random.nextFloat() * 0.4F);
                }
            } catch (Throwable var37) {
                var10 = var37;
                throw var37;
            } finally {
                if (position != null) {
                    if (var10 != null) {
                        try {
                            position.close();
                        } catch (Throwable var33) {
                            var10.addSuppressed(var33);
                        }
                    } else {
                        position.close();
                    }
                }

            }

            if (!world.isClientSide) x();
        }

        var f = 0.98F;
        if (onGround) {
            var position = BlockPosition.fromPool(MathHelper.floor(locX), MathHelper.floor(getBoundingBox().b) - 1, MathHelper.floor(locZ));
            Throwable var11 = null;

            try {
                f = world.getType(position).getBlock().frictionFactor * 0.98F;
            } catch (Throwable var35) {
                var11 = var35;
                throw var35;
            } finally {
                if (position != null) {
                    if (var11 != null) {
                        try {
                            position.close();
                        } catch (Throwable var34) {
                            var11.addSuppressed(var34);
                        }
                    } else {
                        position.close();
                    }
                }

            }
        }

        motX *= f;
        motY *= 0.9800000190734863;
        motZ *= f;
        if (onGround) {
            motY *= -0.5;

            aq();
            var d3 = motX - d0;
            var d4 = motY - d1;
            var d5 = motZ - d2;
            var d6 = d3 * d3 + d4 * d4 + d5 * d5;
            if (d6 > 0.01) impulse = true;
        }

    }

}
