package dev.matswuuu.beeswarm.mod.input.bind.overlay;

import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.bind.container.OverlayBindContainer;
import dev.matswuuu.beeswarm.mod.input.bind.BindManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.renderer.contexts.Overlay;

import java.util.Collection;
import java.util.Comparator;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings("rawtypes")
public abstract class OverlayBindManager<T extends AbstractElement & OverlayBindContainer> implements Manager {

    T bindContainer;
    BindManager bindManager;

    @Override
    public void initialize() {
        Overlay.add(bindContainer);
    }

    public void register(Collection<? extends OverlayBind> binds) {
        for (val bind : binds)
            bindContainer.addBinds(bind.getElement());

        sort();
//        bindManager.register(binds);
    }

    private void sort() {
        val sortedBinds = bindContainer.getBinds().stream()
                .sorted(Comparator.comparingInt(OverlayBindElement::getIndex))
                .toArray(OverlayBindElement[]::new);

        bindContainer.clearBinds();
        bindContainer.addBinds(sortedBinds);
    }

}
