package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.generation.CodeGenerator;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;

import java.util.Collection;

public class BeeSwarmMod extends AbstractSprukkitMod {

    @Override
    public Collection<Class<? extends CodeGenerator>> getGenerators() {
        return CollectionUtils.setOf(
                beeswarm.reflector.Generated.class,
                dev.matswuuu.sprukkit.mod.addons.reflector.Generated.class
        );
    }

}
