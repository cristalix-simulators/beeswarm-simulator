package dev.matswuuu.beeswarm.hive.bee.ability.impale;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntityMoveEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.beeswarm.utils.EntityUtil;
import dev.matswuuu.sprukkit.mod.event.EventManager;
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
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityMoveEvent.class, event -> {
            val entity = event.getEntity();
            if (!(entity instanceof ImpaleSpike)) return;
            val  impaleSpike = (ImpaleSpike) entity;
            if (impaleSpike.getTimeCreated() < System.currentTimeMillis() - 2_000)
                new EntityDieEvent<>(impaleSpike).call();
        });
    }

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
                    .height(5)
                    .location(mob.getLocation())
                    .texture(stinger)
                    .build();
            new EntitySpawnEvent<>(spike).call();
        }
    }

}
