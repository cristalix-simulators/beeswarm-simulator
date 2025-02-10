package dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar;

import dev.matswuuu.beeswarm.mod.element.hud.bind.container.HotBarContainer;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.OverlayBindManager;
import dev.matswuuu.beeswarm.mod.input.bind.BindManager;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModInitializedEvent;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;

@Component
public class HotBarManager extends OverlayBindManager<HotBarContainer> {

    public HotBarManager() {
        super(new HotBarContainer());
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(ModInitializedEvent.class, event ->
                register(BeanInjector.getInstance().getAll(HotBarBind.class)));
    }

}
