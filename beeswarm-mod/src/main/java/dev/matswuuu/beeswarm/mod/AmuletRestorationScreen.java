package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.element.carved.button.DonateButton;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.event.screen.shop.BuyItemEvent;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.test.mod.DebugScreen;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;

public class AmuletRestorationScreen extends AnimatedGuiScreen<CarvedRectangle> {

    public AmuletRestorationScreen() {
        val titleText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_HISTORY_TITLE)
                .setPos(new V3(0, -28));

        val scroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(670, 358))
                .setOriginAndAlign(Relative.CENTER);
        scroll.getLayout()
                .setColumns(5)
                .setSpacing(14);
        scroll.getHandle()
                .setColor(Palette.GREY_62);
        scroll.getBar()
                .setPos(new V3(-4, 0))
                .setColor(Palette.GREY_DARK_62);

        val amulet = Amulet.builder()
                .type("MOON")
                .name("moon-amulet")
                .stats(new ArrayList<>())
                .build();
        for (int i = 0; i < 50; i++) {
            scroll.addChild(new RestorableAmuletElement(amulet, i, 12));
        }

        rootElement = new CarvedRectangle()
                .setSize(new V3(698, 386))
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, scroll);
        addChild(rootElement);
    }

}
