package dev.matswuuu.beeswarm.entity.bee;

import dev.matswuuu.beeswarm.util.V3;
import lombok.val;

public interface EntityBee {

    float DEFAULT_SPEED = 0.032F;

    float getSpeed();

    void setSpeed(float speed);

    V3 getTarget();

    void setTarget(V3 target);

    V3 getPosition();

    void setPosition(V3 position);

    void setYaw(float yaw);

    void setPitch(float pitch);

}
