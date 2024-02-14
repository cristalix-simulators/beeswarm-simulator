package org.matswuuu.particle;

import dev.xdark.clientapi.util.ParticleType;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

public class Particle {
    public static void spawnParticle(ModTransfer data) {
        Enginex.getMinecraft().getParticleManager().spawnEffectParticle(
                ParticleType.CLOUD,
                data.readInt() + 0.5,
                data.readInt() + 1.5,
                data.readInt() + 0.5,
                0,
                0,
                0
        );
    }
}
