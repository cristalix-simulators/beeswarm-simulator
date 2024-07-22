package dev.matswuuu.beeswarm.entity.amulet;

import dev.matswuuu.beeswarm.element.AdvancedGuiScreen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class AmuletConfirmationScreen extends AdvancedGuiScreen {

    public AmuletConfirmationScreen addViews(CarvedRectangle... views) {
        val container = new Container()
                .setSize(new V3(740, 700))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(views);
        addChild(container);
        return this;
    }

}
