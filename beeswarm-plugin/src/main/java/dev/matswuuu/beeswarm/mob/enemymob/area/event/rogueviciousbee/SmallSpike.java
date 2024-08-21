package dev.matswuuu.beeswarm.mob.enemymob.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.token.PublicToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity;
import ru.cristalix.core.datasync.EntityDataParameters;
import ru.cristalix.core.datasync.EntityScaleData;
import ru.cristalix.core.util.UtilEntity;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallSpike extends PublicToken {

    Field field;

    public SmallSpike(Field field, Location location) {
        super("spike", 10, TimeUnit.MINUTES);
        this.field = field;
        create(location);

        var nmsEntity = ((CraftEntity) entity).getHandle();
        nmsEntity.getDataWatcher().register(
                EntityDataParameters.SCALE_DATA, new EntityScaleData(0.35, 0.35, 0.35));
    }

    @Override
    public void rotate() {

    }

}
