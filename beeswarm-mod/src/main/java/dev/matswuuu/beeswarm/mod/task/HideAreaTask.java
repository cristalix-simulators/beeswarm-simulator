package dev.matswuuu.beeswarm.mod.task;

import dev.matswuuu.beeswarm.mod.data.world.hidearea.HideArea;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.timer.data.CancellableTask;
import ru.cristalix.enginex.timer.data.ScheduledTask;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HideAreaTask implements CancellableTask {

    Collection<HideArea> areas;
    Collection<UUID> hidden;

    @Override
    public void run(ScheduledTask scheduledTask) {
        val players = Enginex.getWorld().getLoadedEntityList().stream()
                .filter(e -> e instanceof EntityPlayer &&
                        !Objects.equals(e, Enginex.getPlayer()))
                .collect(Collectors.toSet());

        val inArea = new HashSet<>();
        for (val area : areas) {
            val playersInArea = players.stream()
                    .filter(p -> area.isInArea(p.getX(), p.getY(), p.getZ()))
                    .map(Entity::getUniqueID)
                    .collect(Collectors.toList());
            hidden.addAll(playersInArea);
            inArea.addAll(playersInArea);
        }

        hidden.removeIf(id -> !inArea.contains(id));
    }

}
