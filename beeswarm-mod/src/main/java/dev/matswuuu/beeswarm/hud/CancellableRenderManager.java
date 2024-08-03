package dev.matswuuu.beeswarm.hud;

import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.render.*;
import ru.cristalix.enginex.Enginex;

public class CancellableRenderManager implements Manager {

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(ItemNameRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HealthRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(AirBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HungerRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(ExpBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HotbarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(ArmorRender.class, event -> event.setCancelled(true));
    }

}
