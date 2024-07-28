package dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.event.EventMob;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Bukkit;

import java.util.UUID;

@SuperBuilder
public class RogueViciousBee extends EventMob {

//    public RogueViciousBee(int health, AxisAlignedBB area, Field field) {
//        super("rogueviciousbee", "beeswarm.rogueviciousbee.localizedName", "", health, 15, 0.015, 2, 2, 500, area, field);
//    }


    // todo: move to event
    @Override
    public void addActive(UUID uuid) {
        super.addActive(uuid);

//        var aabb = field.getBb();
//        var pos1 = aabb.getMin();
//        var pos2 = aabb.getMax();
//
//        new AdvancedModTransfer()
//                .writeString(field.getWorld())
//                .writeDouble(pos1.getX())
//                .writeDouble(pos1.getZ())
//                .writeDouble(pos2.getX())
//                .writeDouble(pos2.getZ())
//                .writeDouble(pos1.getY())
//                .send("bss:load_spike_area", Bukkit.getPlayer(uuid));

    }

    @Override
    public void removeActive(UUID uuid) {
        super.removeActive(uuid);
        ModTransferManager.get().send("bss:vicious_left", Bukkit.getPlayer(uuid));
    }

}
