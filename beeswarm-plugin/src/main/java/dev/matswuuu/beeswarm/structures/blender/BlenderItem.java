package dev.matswuuu.beeswarm.structures.blender;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderItem {

    long timeStarted;
    long timeCompleted;
    String itemName;
    int amount;

    public BlenderItem(long timeCompleted, String itemName, int amount) {
        this.timeStarted = System.currentTimeMillis() - timeCompleted;
        this.timeCompleted = timeCompleted;
        this.itemName = itemName;
        this.amount = amount;
    }

    public BlenderItem(String itemName, int amount) {
        this(0, itemName, amount);
    }

    public long getTimeCompleted() {
        return System.currentTimeMillis() - timeStarted;
    }

    public boolean isEnded() {
        return getTimeCompleted() >= amount * 1_000 * 60 * 5L;
    }

}
