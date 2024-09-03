package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike;

import dev.matswuuu.sprukkit.library.util.WorldUtil;
import net.minecraft.server.v1_12_R1.EntityArmorStand;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

public class SpikeEntity extends EntityArmorStand {

    public SpikeEntity(Location spawnLocation) {
        super(WorldUtil.getNMSWorld(spawnLocation));
        setInvisible(true);
        setLocation(spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ(), 0, 0);
    }

}
