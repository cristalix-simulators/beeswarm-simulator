package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import dev.matswuuu.beeswarm.mod.element.screen.BookScreen;
import dev.matswuuu.beeswarm.mod.screen.badge.Badge;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.GuiScreenCloseEvent;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlossaryBeeScreen extends BookScreen {

    List<GlossaryBeeElement> bees = new ArrayList<>();

    public GlossaryBeeScreen(int key) {
        super(key);
    }

    public void addBee(GlossaryBeeElement element) {
        bees.add(element);
    }

    public boolean isLoaded() {
        return !bees.isEmpty();
    }

    @Override
    public void move(int index) {
        backgroundElement.removeChild(bees.get(this.index));

        this.index = index;
        leftButton.setEnabled(index != 0);
        rightButton.setEnabled(index != bees.size() - 1);

        val bee = bees.get(index).setPos(new V3(84, 0));
        backgroundElement.addChild(bee);
    }

    @Override
    public void clearElements() {
        backgroundElement.removeChild(bees.get(index));
        bees.clear();
    }

    @Override
    public void open() {
        move(0);

        super.open();
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(0.5 + 0.5 * progress));
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            val modal = getTopOpenedModal();
            if (modal != null) modal.close();

            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(1 - 0.5 * progress)
            ).onComplete(e -> {
                Enginex.getMinecraft().displayScreen(null);
                fireEvent(new GuiScreenCloseEvent(this));
                Enginex.setCurrentScreen(null);
            });
        }
    }

}
