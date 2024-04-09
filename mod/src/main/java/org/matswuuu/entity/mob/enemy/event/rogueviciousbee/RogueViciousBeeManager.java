package org.matswuuu.entity.mob.enemy.event.rogueviciousbee;

import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTBase;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.nbt.NBTTagString;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.HashMap;


@FieldDefaults(level = AccessLevel.PRIVATE)
public class RogueViciousBeeManager {
    final EntityManager entityManager;

    Spike spike;

    public RogueViciousBeeManager(EntityManager entityManager) {
        this.entityManager = entityManager;

        ModTransfer.registerChannel("bss:spawn_spike", this::spawnSpike);
        ModTransfer.registerChannel("bss:remove_spike", this::removeSpike);
    }

    private void spawnSpike(ModTransfer data) {
        val world = data.readString();
        val x = data.readInt() + 0.5;
        val y = data.readInt() + 0.5;
        val z = data.readInt() + 0.5;

        val nbtMap = new HashMap<String, NBTBase>(){{
            put("beeswarm", NBTTagString.of("spike"));
        }};
        val nbt = NBTTagCompound.of(nbtMap);
        val texture = ItemStack.of(Item.of(1), 0, 0);
        texture.setTagCompound(nbt);

        spike = new Spike(world, texture, x, y, z);
        spike.onEntityDies(e -> {
            entityManager.removeEntity(spike);
            new ModTransfer().send("bss:spike_found");
        });

        entityManager.addEntity(spike);
    }

    private void removeSpike(ModTransfer data) {
        spike.remove();
        entityManager.removeEntity(spike);
    }
}
