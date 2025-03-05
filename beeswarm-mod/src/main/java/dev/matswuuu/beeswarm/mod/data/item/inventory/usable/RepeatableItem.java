package dev.matswuuu.beeswarm.mod.data.item.inventory.usable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.timer.data.CancellableTask;
import ru.cristalix.enginex.timer.data.ScheduledTask;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RepeatableItem extends UsableItem {

    ScheduledTask task;

    public boolean isEnabled() {
        return task != null;
    }

    public void setTask(ScheduledTask task) {
        if (isEnabled()) this.task.cancel();
        this.task = task;
    }

}
