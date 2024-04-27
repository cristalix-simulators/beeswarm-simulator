package org.matswuuu.hive.bee.ability.beamstorm;

import dev.xdark.clientapi.event.Event;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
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
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BeamStormManager {

    public BeamStormManager() {
        ModTransfer.registerChannel("bss:beamstorm", this::summonBeamStorm);
    }

    private void summonBeamStorm(ModTransfer data) {
        val gifted = data.readBoolean();
        val random = new Random();

        while (data.isReadable()) {
            val point1 = new V3(data.readInt() + 0.5, data.readInt(), data.readInt() + 0.5);
            val point2 = point1.clone().add(0, 100, 0);

            val palette = gifted ? Palette.WHITE : random.nextBoolean() ? Palette.YELLOW : Palette.YELLOW_LIGHT;
            LineDrawer.add(new Line(point1, point2, 5, palette.getColor(), 1, TimeUnit.SECONDS));
        }
    }

}
