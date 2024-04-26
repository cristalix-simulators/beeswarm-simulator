package org.matswuuu.hive.bee.ability.beamstorm;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.line.Line;
import org.matswuuu.utils.line.LineDrawer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeamStormManager {

    Set<UUID> lines = new HashSet<>();

    public BeamStormManager() {
        ModTransfer.registerChannel("bss:beamstorm", this::summonBeamStorm);
    }

    private void summonBeamStorm(ModTransfer data) {
        while (data.isReadable()) {
            val uuid = UUID.randomUUID();
            val point1 = new V3(data.readInt() + 0.5, data.readInt(), data.readInt() + 0.5);
            val point2 = point1.clone().add(0, 7, 0);

            LineDrawer.add(uuid, new Line(point1, point2, 1.5f, Palette.YELLOW.getColor()));
        }

        Enginex.getClientApi().syncExecutorService().schedule(() -> {
            for (val line : lines)
                LineDrawer.remove(line);

            lines.clear();
        }, 1, TimeUnit.SECONDS);
    }

}
