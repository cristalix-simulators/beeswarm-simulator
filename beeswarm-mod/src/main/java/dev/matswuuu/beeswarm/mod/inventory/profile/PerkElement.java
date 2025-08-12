package dev.matswuuu.beeswarm.mod.inventory.profile;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.inventory.ItemTooltip;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.util.GLUtils;
import lombok.val;

import java.util.ArrayList;
import java.util.List;

public class PerkElement extends Image {

    public PerkElement(String perk, List<String> characteristics) {
        ImageUtil.setTexture(this, perk);
        setSize(new V3(32, 32));
        setInteractive(true);

        val description = String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, perk);
        val tooltip = ItemTooltip.of(perk, characteristics, description);
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover()) {
                tooltip.updateTooltipPosition(GLUtils.getMousePos());
            }
        });
    }

    public PerkElement(String perk) {
        this(perk, new ArrayList<>());
    }

}
