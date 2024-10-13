package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike;

import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import ru.cristalix.core.datasync.EntityDataParameters;
import ru.cristalix.core.datasync.EntityScaleData;

import java.util.concurrent.TimeUnit;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallSpike extends AbstractSpike {

    Field field;

    public SmallSpike(SmallSpikeBuilder<?, ?> builder) {
        super(builder);
        this.field = builder.field;

        createEntity(location);
        entity.setSlot(EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(itemTexture));
        entity.getDataWatcher().register(
                EntityDataParameters.SCALE_DATA, new EntityScaleData(0.35, 0.35, 0.35));
        spawnEntity(location);
    }

    public abstract static class SmallSpikeBuilder<C extends SmallSpike, B extends SmallSpikeBuilder<C, B>>
            extends AbstractSpike.AbstractSpikeBuilder<C, B> {

        public SmallSpikeBuilder() {
            expireAfter(TimeUnit.MINUTES.toMillis(10));
        }

    }

}
