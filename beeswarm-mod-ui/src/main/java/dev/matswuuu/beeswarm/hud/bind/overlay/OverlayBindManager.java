package dev.matswuuu.beeswarm.hud.bind.overlay;

import dev.matswuuu.beeswarm.hud.bind.element.OverlayBindElement;
import dev.matswuuu.beeswarm.hud.bind.element.container.OverlayBindContainer;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.render.context.type.Overlay;

import java.util.Collection;
import java.util.Comparator;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings("rawtypes")
public abstract class OverlayBindManager<T extends AbstractElement & OverlayBindContainer> implements Manager {

    T bindContainer;

    @Override
    public void initialize() {
        Overlay.add(bindContainer);
    }

    public void register(Collection<? extends OverlayBind> binds) {
        for (val bind : binds)
            bindContainer.addBinds(bind.getElement());

        sort();
    }

    private void sort() {
        val sortedBinds = bindContainer.getBinds().stream()
                .sorted(Comparator.comparingInt(OverlayBindElement::getIndex))
                .toArray(OverlayBindElement[]::new);

        bindContainer.clearBinds();
        bindContainer.addBinds(sortedBinds);
    }

}
