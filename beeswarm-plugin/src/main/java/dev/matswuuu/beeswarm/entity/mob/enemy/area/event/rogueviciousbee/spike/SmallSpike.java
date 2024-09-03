package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike;

import dev.matswuuu.beeswarm.entity.token.EntityPublicToken;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.entity.token.PublicToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import ru.cristalix.core.datasync.EntityDataParameters;
import ru.cristalix.core.datasync.EntityScaleData;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallSpike extends AbstractSpike {

    Field field;

    public SmallSpike(Field field, Location location) {
        super(10, TimeUnit.MINUTES);
        this.field = field;

        createEntity(location);
        entity.setSlot(EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(itemTexture));
        entity.getDataWatcher().register(
                EntityDataParameters.SCALE_DATA, new EntityScaleData(0.35, 0.35, 0.35));
        spawnEntity(location);
    }

}
