package dev.matswuuu.beeswarm.hud;

import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.lifecycle.GameTickPost;
import dev.xdark.clientapi.event.render.*;
import dev.xdark.clientapi.world.GameMode;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.Overlay;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class CancellableRenderManager implements Manager {

    boolean survival;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameTickPost.class, event -> {
            survival = !Enginex.getPlayer().isCreative();
            Overlay.get().getChilds().forEach(e -> e.setEnabled(survival));
        });

        Enginex.registerEvent(ItemNameRender.class, event -> event.setCancelled(survival));
        Enginex.registerEvent(HealthRender.class, event -> event.setCancelled(survival));
        Enginex.registerEvent(AirBarRender.class, event -> event.setCancelled(survival));
        Enginex.registerEvent(HungerRender.class, event -> event.setCancelled(survival));
        Enginex.registerEvent(ExpBarRender.class, event -> event.setCancelled(survival));
        Enginex.registerEvent(HotbarRender.class, event -> event.setCancelled(survival));
        Enginex.registerEvent(ArmorRender.class, event -> event.setCancelled(survival));
    }

}
