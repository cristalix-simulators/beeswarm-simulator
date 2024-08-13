package dev.matswuuu.beeswarm.entity.mob.enemy.area.field;

import dev.matswuuu.beeswarm.entity.EntityUtil;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.AreaMob;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldMob extends AreaMob<FieldMob> {

    double entityScale;

    @Setter
    @NonFinal
    V3 randomLocation = new V3(1, 0, 1);

    public FieldMob(UUID uuid, int maxHealth, Location location,
                    double speed, float width, float height,
                    ItemStack texture, double entityScale) {
        super(uuid, maxHealth, location, speed, width, height, texture);
        this.entityScale = entityScale;
    }

    @Override
    public void create() {
        super.create();
        setScale(entityScale);
    }

    @Override
    public void move() {
        val playerV3 = EntityUtil.getPlayerV3();
        val targetV3 = playerV3.subtract(0, 0.6, 0).add(randomLocation);
        val loc = location.clone().subtract(targetV3).normalize().multiply(-speed).add(location);
        setLocation(loc.setYaw(getTargetYaw(playerV3)));
    }

}
