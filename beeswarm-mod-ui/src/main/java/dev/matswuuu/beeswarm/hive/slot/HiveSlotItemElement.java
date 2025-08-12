package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.data.item.ItemData;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import lombok.val;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

public class HiveSlotItemElement extends Button {

    public HiveSlotItemElement(ItemData itemData) {
        val image = new Image()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER)
                .setInteractive(false);
        ImageUtil.setTexture(image, itemData.getName());

        setButtonColor(ButtonColor.GREY_62);
        setSize(new V3(64, 64));
        addChild(image);

        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) ItemTooltip.update(itemData);
        });
    }

}
