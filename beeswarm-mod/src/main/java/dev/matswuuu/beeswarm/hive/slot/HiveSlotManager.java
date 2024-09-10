package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.utils.Location;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotManager implements Manager {

    List<HiveSlot> hiveSlots = new ArrayList<>();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_SLOTS_LOAD,
                this::loadHiveSlots
        );
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_SLOT_UPDATE,
                this::updateSlot
        );
    }

    private void loadHiveSlots(AdvancedByteBuf data) {
        while (data.isReadable()) {
            val v3 = data.readV3().add(0.5, -0.65, 0.5);
            val yaw = (float) data.readDouble();
            val hiveSlot = HiveSlot.builder()
                    .location(new Location("start", v3, yaw, 0))
                    .build();
            hiveSlots.add(hiveSlot);
        }
    }

    private void updateSlot(AdvancedByteBuf data) {
        var oldHiveSlot = hiveSlots.get(data.readInt());
        val texture = ItemBuilder.builder(Item.of(337))
                .tagInfo("beeswarm", data.readString())
                .get();

        if (oldHiveSlot.getEntity() != null) new EntityDieEvent<>(oldHiveSlot).call();

        val newHiveSlot = oldHiveSlot.toBuilder().texture(texture).build();
        hiveSlots.set(hiveSlots.indexOf(oldHiveSlot), newHiveSlot);
        new EntitySpawnEvent<>(newHiveSlot).call();
    }

    public HiveSlot getHiveSlot(int index) {
        return hiveSlots.get(index);
    }

}
