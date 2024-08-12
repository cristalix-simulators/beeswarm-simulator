package dev.matswuuu.beeswarm;

import net.minecraft.server.v1_12_R1.EntityArmorStand;
import net.minecraft.server.v1_12_R1.EntityZombie;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;

public class Mob extends EntityZombie {

    public Mob(World world) {
        super(((CraftWorld) world).getHandle());

    }

}
