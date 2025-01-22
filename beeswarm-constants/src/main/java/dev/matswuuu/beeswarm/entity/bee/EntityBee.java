package dev.matswuuu.beeswarm.entity.bee;

import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.util.V3;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.List;

public interface EntityBee {

    default double getSpeed() {
        return 0.032F;
    }

    V3 getTarget();

    void setTarget(V3 target);

    V3 getPosition();

    void setPosition(V3 position);

}
