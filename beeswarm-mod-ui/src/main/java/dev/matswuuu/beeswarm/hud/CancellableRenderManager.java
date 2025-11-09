package dev.matswuuu.beeswarm.hud;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.render.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.Overlay;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CancellableRenderManager implements Manager {

    boolean survival;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(RenderTickPre.class, event -> {
            survival = !Enginex.getPlayer().isCreative();
            val debugHidden = Enginex.getGameSettings().isDebugInfoHidden();
            val enabled = survival && debugHidden;

            for (val element : Overlay.get().getChildren()) {
                element.setEnabled(enabled);
            }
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
