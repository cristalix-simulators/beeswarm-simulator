package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.sprukkit.library.util.WorldUtil;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EntityArmorStand;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityHeadRotation;
import net.minecraft.server.v1_12_R1.World;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class EntityPublicToken extends EntityArmorStand {

    final double startY;

    @Setter
    boolean canRotate = true;
    float yaw;
    double animationStep;

    public EntityPublicToken(Location location, ItemStack texture) {
        super(WorldUtil.getNMSWorld(location));
        startY = location.getY();
        setSlot(EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(texture));
        setInvisible(true);
        setNoGravity(true);
        canMove = false;
        canPickUpLoot = false;
    }

    @Override
    public void B_() {
        if (!canRotate) return;

        yaw = yaw == 360 ? 0 : yaw + 18;
        animationStep = animationStep >= Math.pow(Math.PI, 2) ? 1 : animationStep + 0.1;
        setLocation(locX, startY + animationStep, locZ, yaw, 0);
    }

}
