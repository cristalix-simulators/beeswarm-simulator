package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;

import java.util.concurrent.TimeUnit;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Spike extends AbstractSpike {

    boolean alive;

    public Spike(SpikeBuilder<?, ?> builder) {
        super(builder);
        createEntity(location.clone().add(0.5, 0, 0.5));
        spawnEntity(location);
    }

    public int getEntityId() {
        return entity.id;
    }

    public void appear() {
        alive = true;
        entity.setSlot(EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(itemTexture));
    }

    public static abstract class SpikeBuilder<C extends Spike, B extends SpikeBuilder<C, B>>
            extends AbstractSpikeBuilder<C, B> {

        public SpikeBuilder() {
            expireAfter(TimeUnit.SECONDS.toMillis(5));
        }

    }

}
