package dev.matswuuu.beeswarm.mod.screen.slot;

import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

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
