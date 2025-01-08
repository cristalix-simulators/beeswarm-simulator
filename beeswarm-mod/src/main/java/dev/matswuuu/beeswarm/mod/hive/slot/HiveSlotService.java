package dev.matswuuu.beeswarm.mod.hive.slot;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.Bee;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.utils.SettingsConstants;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Text;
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

    @Setter
    @Getter
    @NonFinal
    boolean converting;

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

    public void convertPollen(Bee bee) {
        val index = bee.getIndex();
        val beeLocation = bee.getLocation();
        val playerLocation = EntityUtil.getPlayerV3();

        if (bee.isMovingToPlayer()) {
            bee.moveTo(playerLocation);
            if (beeLocation.squaredDistance(playerLocation) < 0.01) {
                ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_CONVERTED_HONEY, index);
                bee.setMovingToPlayer(false);
            }
            return;
        }

        val slotLocation = hiveSlots.get(index).getMid();
        if (beeLocation.squaredDistance(slotLocation) <= 0.01) {
            val entity = bee.getEntity();
            val yaw = entity.getPrevRotationYaw();

            if (yaw >= 360 * 2) bee.setMovingToPlayer(true);
            else entity.setYaw(yaw + 20);
        } else {
            bee.moveTo(slotLocation);
        }
    }

}
