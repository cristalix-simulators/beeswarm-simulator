package dev.matswuuu.beeswarm.mod.hive.slot;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.screen.slot.HiveSlotScreen;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.beeswarm.mod.utils.SettingsConstants;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.block.BlockRightClick;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.math.Vec3i;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotService implements Manager {

    HiveSlotScreen screen = new HiveSlotScreen();

    @Getter
    Map<Vec3i, HiveSlot> hiveSlots = new LinkedHashMap<>();
    BeeService beeService;
    ItemService itemService;
    SettingsService settingsService;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(BlockRightClick.class, event -> {
            if (Enginex.getCurrentScreen() != null) return;

            val pos = event.getPosition();
            val hiveSlot = hiveSlots.get(pos);
            if (hiveSlot == null) return;
            if (EntityUtil.getPlayerV3().squaredDistance(hiveSlot.getPos()) > 25) return;

            updateScreen(getHiveSlotIndex(hiveSlot));
            screen.open();
        });
    }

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
            val v3 = data.readV3();
            val hiveSlot = new HiveSlot(v3);
            hiveSlot.setEnabled(enabled);

            hiveSlots.put(hiveSlot.getBlockPos(), hiveSlot);
            WorldContext.add(hiveSlot);
        }
    }

    private void updateSlot(AdvancedByteBuf data) {
        val index = data.readInt();
        if (index >= hiveSlots.size()) return;
        if (Enginex.getCurrentScreen() instanceof HiveSlotScreen) updateScreen(index);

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

    private void updateScreen(int beeIndex) {
        val bee = beeService.getBee(beeIndex);
        if (bee == null) {
            val items = itemService.getItems(InventoryItem.Category.EGG);
            screen.update(beeIndex, null, null, items);
        } else {
            val items = itemService.getItems(InventoryItem.Category.EGG, InventoryItem.Category.TREAT);

            // todo: Remove costyl
            val jelly = itemService.getItem("royal-jelly");
            val starJelly = itemService.getItem("star-jelly");
            if (jelly != null) items.add((InventoryItem) jelly);
            if (starJelly != null) items.add((InventoryItem) starJelly);

            val beeData = beeService.getBeeData(bee.getName());
            screen.update(beeIndex, bee, beeData, items);
        }
    }

    public HiveSlot getHiveSlot(int beeIndex) {
        return new ArrayList<>(hiveSlots.values()).get(beeIndex);
    }

    public int getHiveSlotIndex(HiveSlot hiveSlot) {
        return new ArrayList<>(hiveSlots.values()).indexOf(hiveSlot);
    }

}
