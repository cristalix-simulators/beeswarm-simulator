package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.generation.CodeGenerator;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.event.render.ItemNameRender;
import ru.cristalix.enginex.Enginex;

import java.util.Collection;
import java.util.List;

public class BeeSwarmMod extends AbstractSprukkitMod {

    @Override
    public Collection<Class<? extends CodeGenerator>> getGenerators() {
        return CollectionUtils.setOf(
                beeswarm.reflector.Generated.class,
                dev.matswuuu.sprukkit.mod.addons.reflector.Generated.class
        );
    }

}
