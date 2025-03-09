package dev.matswuuu.beeswarm.mod;

import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class AmuletRestorationScreen extends GuiScreenResize<VerticalLayout> {

    public AmuletRestorationScreen() {
        super(new VerticalLayout());

        val scroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(606, 382))
                .setPos(new V3(14, 14));
        scroll.getLayout()
                .setColumns(5)
                .setSpacing(14);
        scroll.getHandle()
                .setColor(Palette.GREY_62);
        scroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        getRootElement()
                .setInset(14)
                .setColor(Palette.GREY_DARK_62);
    }

}
