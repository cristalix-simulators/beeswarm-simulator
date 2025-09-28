package dev.matswuuu.beeswarm.data.entity.bee;

import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.beeswarm.util.V3;

import java.util.Arrays;
import java.util.List;

public interface EntityBee {

    List<Integer> POLLEN_ID = Arrays.asList(38, 3154);

    float DEFAULT_SPEED = 0.04F;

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

    V3 getPrevPosition();

    void setPrevPosition(V3 prevPosition);

    void setYaw(float yaw);

    void setPitch(float pitch);

}
