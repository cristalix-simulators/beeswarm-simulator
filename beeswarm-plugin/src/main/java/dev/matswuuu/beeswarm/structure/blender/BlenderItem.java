package dev.matswuuu.beeswarm.structure.blender;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.Duration;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderItem {

    public static final long TIME_PER_ITEM = Duration.ofMinutes(5).toMillis();

    long timeStarted;
    String itemName;
    long amount;

    public BlenderItem(long timeCompleted, String itemName, long amount) {
        this.timeStarted = System.currentTimeMillis() - timeCompleted;
        this.itemName = itemName;
        this.amount = amount;
    }

    public BlenderItem(String itemName, long amount) {
        this(0, itemName, amount);
    }

    public long getTimeCompleted() {
        return System.currentTimeMillis() - timeStarted;
    }

    public boolean isEnded() {
        return getTimeCompleted() >= amount * TIME_PER_ITEM;
    }

}
