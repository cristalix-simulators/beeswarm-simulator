package dev.matswuuu.beeswarm.mod.service.hide;

import dev.matswuuu.beeswarm.mod.data.world.hidearea.HideArea;
import dev.matswuuu.beeswarm.mod.task.HideAreaTask;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HideService implements Manager {

    Collection<HideArea> areas = new HashSet<>();
    Collection<UUID> hidden = new HashSet<>();

    @Override
    public void initialize() {
        val task = new HideAreaTask(areas, hidden);
        Enginex.getTimerManager().every(1, task);
    }

}
