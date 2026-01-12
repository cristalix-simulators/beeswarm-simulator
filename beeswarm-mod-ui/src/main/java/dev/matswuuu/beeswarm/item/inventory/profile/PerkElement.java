package dev.matswuuu.beeswarm.item.inventory.profile;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.V3;
import lombok.val;

import java.util.ArrayList;
import java.util.List;

public class PerkElement extends Image {

    public PerkElement(String perk, List<String> characteristics) {
        ImageUtil.setTexture(this, perk);
        setSize(new V3(32, 32));
        setInteractive(true);

        val localizedName = String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, perk);
        val description = String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, perk);
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover()) {
                ItemTooltip.update(localizedName, characteristics, description);
            }
        });
    }

    public PerkElement(String perk) {
        this(perk, new ArrayList<>());
    }

}
