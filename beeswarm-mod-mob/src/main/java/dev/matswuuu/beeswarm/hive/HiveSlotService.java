package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlotService implements Manager {

    List<V3> slots = new ArrayList<>();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.HIVE_SLOTS_LOAD,
                this::loadHiveSlots
        );
    }

    private void loadHiveSlots(AdvancedByteBuf data) {
        while (data.isReadable()) {
            val v3 = data.readV3().add(0.5, -0.25, 0.5);
            slots.add(v3);
        }
    }

    public V3 getHiveSlot(int beeIndex) {
        return slots.get(beeIndex);
    }

}
