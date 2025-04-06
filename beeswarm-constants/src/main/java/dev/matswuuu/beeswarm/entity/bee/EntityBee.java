package dev.matswuuu.beeswarm.entity.bee;

import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.beeswarm.util.V3;

public interface EntityBee {

    float DEFAULT_SPEED = 0.036F;

    long getBond();

    boolean isGifted();

    default int getLevel() {
        return BeeUtil.getBeeLevel(getBond());
    }

    default float getSpeed() {
        return BeeUtil.getSpeed(this);
    }

    V3 getTarget();

    void setTarget(V3 target);

    V3 getPosition();

    void setPosition(V3 position);

    void setYaw(float yaw);

    void setPitch(float pitch);

}
