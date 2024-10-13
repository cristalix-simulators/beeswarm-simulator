package dev.matswuuu.beeswarm.mod.entity.gumdrop;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.hive.bee.Bee;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GumdropManager implements Manager {

    List<Integer> ids = Arrays.asList(2, 5, 10);

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.ITEM_GUMDROP_SPAWN,
                V3.class, this::spawn
        );
    }

    private void spawn(Collection<V3> v3s) {
        for (val v3 : v3s) {
            val gumdrop = Gumdrop.builder()
                    .width(3)
                    .height(3)
                    .texture(ItemStack.of(Item.of(252), 1, RandomUtils.getRandomElement(ids)))
                    .location(new Location(v3))
                    .scale(RandomUtils.nextInt(1, 4))
                    .build();
            new EntitySpawnEvent<>(gumdrop).call();
        }
    }

}
