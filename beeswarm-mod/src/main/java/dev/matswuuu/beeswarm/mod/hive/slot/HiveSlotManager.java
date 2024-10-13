package dev.matswuuu.beeswarm.mod.hive.slot;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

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
            val v3 = data.readV3().add(0.5, -0.25, 0.5);
            hiveSlots.add(new HiveSlot(v3));
        }
    }

    private void updateSlot(AdvancedByteBuf data) {
        val hiveSlot = hiveSlots.get(data.readInt());
        val oldEntity = hiveSlot.getEntity();
        if (oldEntity != null) Enginex.getWorld().removeEntity(oldEntity);

        val entity = Enginex.getWorld().getEntity(data.readInt());
        if (entity == null) return;

        val x = entity.getX() - 0.5;
        val y = entity.getY() - 0.5;
        val z = entity.getZ();
        val bb = AxisAlignedBB.of(x, y, z, x + 0.95, y + 0.95, z + 0.95);
        entity.setEntityBoundingBox(bb);
        hiveSlot.setEntity(entity);
    }

    public HiveSlot getHiveSlot(int index) {
        return hiveSlots.get(index);
    }

}
