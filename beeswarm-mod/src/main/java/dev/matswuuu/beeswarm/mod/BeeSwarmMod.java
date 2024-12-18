package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.reflector.Generated;
import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.generation.CodeGenerator;
import ru.cristalix.enginex.util.math.MathUtil;

public class BeeSwarmMod extends AbstractSprukkitMod {

    @Override
    public Class<? extends CodeGenerator> getGeneratorClass() {
        return Generated.class;
    }

}
