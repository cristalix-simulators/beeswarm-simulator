package dev.matswuuu.beeswarm.mod.screen.amulet.history;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collections;
import java.util.List;

public class AmuletRestorationScreen extends AnimatedGuiScreen<CarvedRectangle> {

    public AmuletRestorationScreen(List<Amulet> amulets) {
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

        Collections.reverse(amulets);
        for (var i = 0; i < amulets.size(); i++) {
            val amulet = amulets.get(i);
            scroll.addChild(new RestorableAmuletElement(amulet, i, getRestorationPrice(amulet)));
        }

        val emptyText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_HISTORY_EMPTY_TEXT)
                .setAutoSkip(300)
                .setScale(1.24)
                .setOriginAndAlign(Relative.CENTER)
                .setEnabled(amulets.isEmpty());

        rootElement = new CarvedRectangle()
                .setSize(new V3(698, 386))
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, scroll, emptyText);
        addChild(rootElement);
    }

    private int getRestorationPrice(Amulet amulet) {
        val stats = amulet.getStats();
        val positive = stats.stream().filter(v -> v.getValue() > 0).count();
        val negative = stats.size() - positive;
        return (int) (positive * 5 - negative * 2);
    }

}
