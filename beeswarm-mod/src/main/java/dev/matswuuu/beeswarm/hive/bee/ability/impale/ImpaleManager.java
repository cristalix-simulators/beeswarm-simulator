package dev.matswuuu.beeswarm.hive.bee.ability.impale;

import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTBase;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.nbt.NBTTagString;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;

import java.util.HashMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ImpaleManager implements InitializableManager {

    EntityManager entityManager;
    BeeManager beeManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:impale", this::impale);
    }

    private void impale(AdvancedModTransfer data) {
        val nbtMap = new HashMap<String, NBTBase>(){{
            put("beeswarm", NBTTagString.of("spike"));
        }};
        val nbt = NBTTagCompound.of(nbtMap);
        val texture = ItemStack.of(Item.of(1), 0, 0);
        texture.setTagCompound(nbt);

        for (val mob : beeManager.getTargetMobs()) {
            val spike = new ImpaleSpike(texture, mob.getEntityV3());
            spike.onEntityDie(entityManager::removeEntity);

            entityManager.addEntity(spike);
        }

    }

}
