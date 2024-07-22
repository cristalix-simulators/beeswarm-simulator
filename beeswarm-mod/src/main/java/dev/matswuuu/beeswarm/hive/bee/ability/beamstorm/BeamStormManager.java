package dev.matswuuu.beeswarm.hive.bee.ability.beamstorm;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.line.Line;
import dev.matswuuu.sprukkit.utils.line.LineDrawer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BeamStormManager implements InitializableManager {

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:beamstorm", this::summonBeamStorm);
    }
    
    private void summonBeamStorm(AdvancedModTransfer data) {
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
