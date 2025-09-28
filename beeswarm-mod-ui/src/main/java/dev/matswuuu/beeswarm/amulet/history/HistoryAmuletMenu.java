package dev.matswuuu.beeswarm.amulet.history;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.element.CloseText;
import dev.matswuuu.beeswarm.element.ConfirmationModal;
import gg.cristalix.enginex.Enginex;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.List;

import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;

public class HistoryAmuletMenu extends AnimatedGuiScreen<CarvedRectangle> {

    public HistoryAmuletMenu(List<Amulet> amulets,
                             int price,
                             double discount) {
        val titleText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_HISTORY_TITLE)
                .setPos(new V3(14, 14));
        val closeText = new CloseText(this)
                .setPos(new V3(-14, 14));

        val scroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(670, 358))
                .setPos(new V3(14, 14 + titleText.getSize().getY() + 14))
                .setEnabled(!amulets.isEmpty());
        scroll.getLayout()
                .setColumns(5)
                .setSpacing(14);
        scroll.getHandle()
                .setColor(Palette.GREY_62);
        scroll.getBar()
                .setPos(new V3(-4, 0))
                .setColor(Palette.GREY_DARK_62);

        val confirmationModal = new ConfirmationModal(this);
        addModal(confirmationModal);

        for (var i = 0; i < amulets.size(); i++) {
            val amulet = amulets.get(i);
            scroll.addChild(0, new RestorableAmuletElement(amulet, i, confirmationModal, price, discount));
        }

        val emptyText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_HISTORY_EMPTY_TEXT)
                .setAutoSkip(300)
                .setScale(1.24)
                .setOriginAndAlign(Relative.CENTER)
                .setEnabled(amulets.isEmpty());

        rootElement = new CarvedRectangle()
                .setSize(new V3(698, 386 + 16 + 14))
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, closeText, scroll, emptyText);
        addChild(rootElement);
    }

}
