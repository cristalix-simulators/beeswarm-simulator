package dev.matswuuu.beeswarm.mod.screen.slot;

import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlotItemElement extends Button {

    InventoryItem item;

    public HiveSlotItemElement(InventoryItem item) {
        this.item = item;

        val image = new Image(item.getName())
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER)
                .setInteractive(false);

        setButtonColor(ButtonColor.GREY_62);
        setSize(new V3(64, 64));
        addChild(image);

        registerEvents();
    }

    private void registerEvents() {
        val tooltip = ItemTooltip.of(item.getName(), item.getCharacteristics(), item.getDescription());
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                tooltip.updateTooltipPosition(GLUtils.getMousePos());
            }
        });
        registerEvent(PreTickEvent.class, event -> {
            val amount = item.getAmount();
            if (amount == -1) setEnabled(false);
        });
    }

}
