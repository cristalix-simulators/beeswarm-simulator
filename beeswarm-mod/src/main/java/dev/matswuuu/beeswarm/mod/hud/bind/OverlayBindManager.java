package dev.matswuuu.beeswarm.mod.hud.bind;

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
public class OverlayBindManager implements Manager {

    AbstractElement<?> layout;
    BindManager bindManager;

    @Override
    public void initialize() {
        Overlay.add(layout);
    }

    public void register(Collection<? extends OverlayBind> binds) {
        for (val bind : binds)
            layout.addChild(bind.getElement());

        sort();
        bindManager.register(binds);
    }

    private void sort() {
        val children = layout.getChilds();
        children.sort(Comparator.comparingInt(e -> ((OverlayBindElement) e).getIndex()));

        layout.clearChilds();
        for (val child : children)
            layout.addChild(child);
    }

}
