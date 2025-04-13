package dev.matswuuu.beeswarm.mod.data.item.inventory.usable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RepeatableItem extends UsableItem {

    int usagePeriod;
    long nextUse;

    public boolean isEnabled() {
        return usagePeriod > 0;
    }

    public void setUsagePeriod(int usagePeriod) {
        this.usagePeriod = usagePeriod;
        this.nextUse = 0;
    }

}
