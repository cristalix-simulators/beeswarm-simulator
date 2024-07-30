package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.Moving;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventMob extends EnemyMob<EventMob> implements Moving {

    boolean gifted;

    @NonFinal
    V3 target;

    public EventMob(UUID uuid, int maxHealth, Location location,
                    double speed, float width, float height,
                    ItemStack texture, boolean gifted) {
        super(uuid, maxHealth, location, speed, width, height, texture);
        this.gifted = gifted;
    }

    public void setTarget(V3 target) {
        this.target = target.add(0, 3, 0);
    }

    @Override
    public void move() {
        // todo: check uselessness
        if (location.squaredDistance(target) < 0.01) {
            val yaw = entity.getPrevRotationYaw() + 20;
            entity.setYaw(yaw);
            entity.setRotationYawHead(yaw);
            return;
        }

        val vector = location.clone().subtract(target).normalize().multiply(-speed).add(location);
        setLocation(vector.setYaw(getTargetYaw(target)));
    }

}
