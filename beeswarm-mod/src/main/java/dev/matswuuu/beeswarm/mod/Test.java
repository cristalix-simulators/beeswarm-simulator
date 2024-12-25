package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;
import ru.cristalix.enginex.Enginex;

public class Test implements Manager {

    @Override
    public void initialize() {
        Enginex.getTimerManager().every(1, self -> {
            val world = Enginex.getWorld();
            val blockState = world.getBlockState(0, 100, 0);
            for (val property : blockState.getProperties().entrySet()) {
                System.out.println(property.getKey() + ": " + property.getValue());
            }
        });
    }

}
