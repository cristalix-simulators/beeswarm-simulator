package dev.matswuuu.beeswarm.mod.screen.glossary;

import dev.matswuuu.beeswarm.mod.element.screen.BookScreen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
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
        mainElement.removeChild(bees.get(this.index));

        this.index = index;
        leftButton.setEnabled(index != 0);
        rightButton.setEnabled(index != bees.size() - 1);

        val bee = bees.get(index).setPos(new V3(84, 0));
        mainElement.addChild(bee);
    }

    @Override
    public void clearElements() {
        mainElement.removeChild(bees.get(index));
        bees.clear();
    }

}
