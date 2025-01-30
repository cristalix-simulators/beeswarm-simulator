package dev.matswuuu.beeswarm.mod.hive.slot;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.utils.SettingsConstants;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotService implements Manager {

    @Getter
    List<HiveSlot> hiveSlots = new ArrayList<>();
    @AutowiredBean
    SettingsService settingsService;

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
        val enabled = settingsService.getBoolean(SettingsConstants.SHOW_BEES_LEVEL);

        while (data.isReadable()) {
            val v3 = data.readV3().add(0.5, -0.25, 0.5);
            val hiveSlot = new HiveSlot(v3);
            hiveSlot.setEnabled(enabled);

            hiveSlots.add(hiveSlot);
            WorldContext.add(hiveSlot);
        }
    }

    private void updateSlot(AdvancedByteBuf data) {
        val index = data.readInt();
        if (index >= hiveSlots.size()) return;
        val hiveSlot = hiveSlots.get(index);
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
        hiveSlot.setLevel(data.readInt());
    }

    public HiveSlot getHiveSlot(int beeIndex) {
        return hiveSlots.get(beeIndex);
    }

}
