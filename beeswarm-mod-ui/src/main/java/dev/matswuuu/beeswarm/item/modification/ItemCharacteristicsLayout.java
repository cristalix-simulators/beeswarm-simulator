package dev.matswuuu.beeswarm.item.modification;

import dev.matswuuu.beeswarm.amulet.StatsMask;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

public class ItemCharacteristicsLayout extends VerticalLayout {

    StatsMask statsMask;

    public ItemCharacteristicsLayout() {
        this.statsMask = new StatsMask();

        setSpacing(8);
        setColor(Palette.GRAY_DARK_62);
    }

}
