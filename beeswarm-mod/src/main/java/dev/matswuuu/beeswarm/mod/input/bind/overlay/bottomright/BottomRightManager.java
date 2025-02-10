package dev.matswuuu.beeswarm.mod.input.bind.overlay.bottomright;

import dev.matswuuu.beeswarm.mod.element.hud.bind.container.BottomRightBindContainer;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.OverlayBindManager;
import dev.matswuuu.beeswarm.mod.input.bind.BindManager;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModInitializedEvent;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;

@Component
public class BottomRightManager extends OverlayBindManager<BottomRightBindContainer> {

    public BottomRightManager() {
        super(new BottomRightBindContainer());
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(ModInitializedEvent.class, event ->
                    register(BeanInjector.getInstance().getAll(BottomRightBind.class)));
    }

}
