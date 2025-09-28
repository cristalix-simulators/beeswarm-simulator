package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.ald.settings.SettingsServiceImpl;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.math.Vec3i;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotService implements Manager {

    @Getter
    Map<Vec3i, HiveSlot> hiveSlots = new LinkedHashMap<>();
    BeeService beeService;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.HIVE_SLOTS_LOAD,
                this::loadHiveSlots
        );
        modTransferManager.registerChannel(
                MessageChannel.HIVE_SLOT_UPDATE,
                this::updateSlot
        );
    }

    private void loadHiveSlots(AdvancedByteBuf data) {
        while (data.isReadable()) {
            val v3 = data.readV3();
            val hiveSlot = new HiveSlot(v3);
            hiveSlots.put(hiveSlot.getBlockPos(), hiveSlot);
            WorldContext.add(hiveSlot);
        }
    }

    private void updateSlot(AdvancedByteBuf data) {
        val index = data.readInt();
        if (index >= hiveSlots.size()) return;

        val entityId = data.readInt();
        val entity = Enginex.getWorld().getEntity(entityId);

        if (entity != null) {
            val x = entity.getX() - 0.5;
            val y = entity.getY() - 0.5;
            val z = entity.getZ();
            val bb = AxisAlignedBB.of(x, y, z, x + 0.95, y + 0.95, z + 0.95);
            entity.setEntityBoundingBox(bb);

            val bee = beeService.getBee(index);
            val hiveSlot = getHiveSlot(index);
            hiveSlot.setEntity(entity);
            hiveSlot.setLevel(bee == null ? -1 : bee.getLevel());
        }
    }

    public HiveSlot getHiveSlot(int beeIndex) {
        return new ArrayList<>(hiveSlots.values()).get(beeIndex);
    }

}
