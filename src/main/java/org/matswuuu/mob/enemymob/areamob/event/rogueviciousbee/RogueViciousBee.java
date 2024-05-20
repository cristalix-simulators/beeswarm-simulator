package org.matswuuu.mob.enemymob.areamob.event.rogueviciousbee;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.matswuuu.field.Field;
import org.matswuuu.mob.enemymob.areamob.event.EventMob;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.AxisAlignedBB;

import java.util.UUID;

public class RogueViciousBee extends EventMob {

    public RogueViciousBee(int health, AxisAlignedBB area, Field field) {
        super("vicious_bee", "beeswarm.rogueviciousbee.localizedName", "", health, 15, 8, 0.015, 2, 2, 500, area, field);
    }

    @Override
    public void addActive(UUID uuid) {
        super.addActive(uuid);

        val aabb = field.getAabb();
        val pos1 = aabb.getMin();
        val pos2 = aabb.getMax();

        new AdvancedModTransfer()
                .writeString(field.getWorld())
                .writeDouble(pos1.getX())
                .writeDouble(pos1.getZ())
                .writeDouble(pos2.getX())
                .writeDouble(pos2.getZ())
                .writeDouble(pos1.getY())
                .send("bss:load_spike_area", Bukkit.getPlayer(uuid));
    }

    @Override
    public void removeActive(UUID uuid) {
        super.removeActive(uuid);

        new AdvancedModTransfer().send("bss:vicious_left", Bukkit.getPlayer(uuid));
    }

}
