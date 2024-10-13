package dev.matswuuu.beeswarm.mod.hive.bee.ability.beamstorm;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.utils.line.Line;
import dev.matswuuu.beeswarm.mod.utils.line.LineDrawer;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Random;
import java.util.concurrent.TimeUnit;

public class BeamStormManager implements Manager {

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_BEE_TOKEN_BEAM_STORM,
                this::summonBeamStorm
        );
    }
    
    private void summonBeamStorm(AdvancedByteBuf data) {
        val gifted = data.readBoolean();
        val random = new Random();

        while (data.isReadable()) {
            val point1 = new V3(data.readInt() + 0.5, data.readInt(), data.readInt() + 0.5);
            val point2 = point1.clone().add(0, 100, 0);
            val palette = gifted ? Palette.WHITE : random.nextBoolean() ? Palette.YELLOW : Palette.YELLOW_LIGHT;
            LineDrawer.add(new Line(point1, point2, 5, palette, 1, TimeUnit.SECONDS));
        }
    }
    
}
