package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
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
            val v3 = data.readV3();
            slots.add(v3);
        }
    }

    public V3 getHiveSlot(int beeIndex) {
        return slots.get(beeIndex);
    }

}
