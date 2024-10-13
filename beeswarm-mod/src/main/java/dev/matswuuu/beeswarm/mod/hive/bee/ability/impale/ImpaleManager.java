package dev.matswuuu.beeswarm.mod.hive.bee.ability.impale;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ImpaleManager implements Manager {

    BeeManager beeManager;
    ItemStack stinger = ItemBuilder.builder(Item.of(337))
            .tagCompound("beeswarm", "spike")
            .get();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_BEE_TOKEN_IMPALE,
                data -> impale()
        );
    }

    private void impale() {
        for (val mob : beeManager.getTargetMobs()) {
            val spike = ImpaleSpike.builder()
                    .width(2)
                    .height(3)
                    .location(mob.getLocation())
                    .texture(stinger)
                    .build();
            new EntitySpawnEvent<>(spike).call();
        }
    }

}
