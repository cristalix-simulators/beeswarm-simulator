package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.badge.BadgeManager;
import dev.matswuuu.beeswarm.bytebuf.handlers.badge.BadgeReader;
import dev.matswuuu.sprukkit.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.val;
import ru.cristalix.enginex.Enginex;

public class BeeSwarmMod extends AbstractSprukkitMod {

    @Override
    public void asyncOnLoad() {
        Enginex.getCustomTooltip().setEnableCustomTooltip(true);
        super.asyncOnLoad();

        registerHandlers();
        registerManagers();
    }

    private void registerHandlers() {
        val byteBufHandlerService = managerInjector.get(ByteBufHandlerService.class);
        byteBufHandlerService.registerHandlers(
                new BadgeReader()
        );
    }

    private void registerManagers() {
        managerInjector.register(new BadgeManager());
    }

}
