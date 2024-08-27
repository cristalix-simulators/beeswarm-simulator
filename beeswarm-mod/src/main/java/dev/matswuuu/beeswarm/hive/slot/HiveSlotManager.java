package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotManager implements Manager {

    List<HiveSlot> hiveSlots = new ArrayList<>();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_SLOT_CREATE,
                HiveSlot.class, this::createSlot
        );
    }

    public HiveSlot getHiveSlot(int index) {
        return hiveSlots.get(index);
    }

    private void createSlot(HiveSlot hiveSlot) {
        hiveSlots.stream()
                .filter(v -> v.getMid().equals(hiveSlot.getMid()))
                .findFirst()
                .ifPresent(v -> {
                    hiveSlots.remove(v);
                    new EntityDieEvent<>(v).call();
                });

        hiveSlots.add(hiveSlot);
        new EntitySpawnEvent<>(hiveSlot).call();
    }

}
