package dev.matswuuu.beeswarm.hud.bar;

import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import lombok.val;

public class PhenomenonElement extends ProgressBar {

    public PhenomenonElement(String localizedName,
                             String texture,
                             String description) {
        super(0, 0, Palette.GRAY_DARK_62);

        setSize(new V3(48, 48));
        getTextElement()
                .setValue(texture)
                .setScale(1.8);

        val tooltip = TooltipData.builder()
                .title(localizedName)
                .linesArray(description)
                .cornerColor(Palette.CYAN_LIGHT)
                .build();
        setTooltip(tooltip);
    }

}
