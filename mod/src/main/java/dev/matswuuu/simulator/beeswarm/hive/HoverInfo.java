package dev.matswuuu.simulator.beeswarm.hive;

import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

public class HoverInfo extends VerticalLayout {

    public HoverInfo() {
        setInset(14);
        setSpacing(8);
        setCarveSize(2);
        setColor(Palette.BLACK_62);
        setSize(new V3(100, 100));
        setPos(new V3(0, 16));
        setOriginAndAlign(Relative.TOP);
        setSkipRenderWhenPlayerListOpen(true);
        setSkipRenderWhenDebugInfoOpen(true);
    }

    public void setElements(AbstractElement<?>... elements) {
        clearChildren();
        addChild(elements);
    }

}
