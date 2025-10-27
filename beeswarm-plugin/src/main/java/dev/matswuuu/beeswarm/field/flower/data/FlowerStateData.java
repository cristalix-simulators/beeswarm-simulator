package dev.matswuuu.beeswarm.field.flower.data;

import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public abstract class FlowerStateData {

    long removeTime;

    public FlowerStateData(long removeTime) {
        this.removeTime = removeTime;
    }

    public abstract FlowerStateKey getStateKey();

    public boolean isExpired() {
        return System.currentTimeMillis() >= removeTime;
    }

}
