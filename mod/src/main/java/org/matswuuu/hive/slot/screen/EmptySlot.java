package org.matswuuu.hive.slot.screen;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.inventory.InventoryItem;
import org.matswuuu.inventory.InventoryManager;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmptySlot extends GuiScreen {
    InventoryManager inventoryManager;
    Flex flex;

    public EmptySlot(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;

        val closeText = new Text("\uE0EC")
                .setOriginAndAlign(Relative.CENTER)
                .setPos(new V3(3, 0))
                .setScale(new V3(1.1, 1.1));

        val closeButton = new Button(ButtonColor.RED)
                .setOutline(0)
                .setSize(new V3(30, 30))
                .setPos(new V3(-15, 15))
                .setTooltip("Закрыть")
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(closeText);
        closeButton.onLeftClick(e -> close());

        flex = (Flex) new Flex(LayoutPriority.HORIZONTAL, 230, 10)
                .setOriginAndAlign(Relative.CENTER);

        val bgRectangle = new CarvedRectangle(2)
                .setSize(new V3(250, 160))
                .setColor(Palette.GREY_DARK.alpha(0.5))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(closeButton, flex);

        addChild(bgRectangle);
    }

    public void open(int index) {
        flex.clearChilds();

        val items = inventoryManager.getItems(InventoryItem.Type.EGG);
        for (val i : items)
            flex.addChild(createItemRect(i, index));

        super.open();
    }

    private AbstractElement createItemRect(InventoryItem item, int index) {
        val rl = ResourceLocation.of("minecraft", "mcpatcher/cit/" + item.getName() + ".png");
        val image = (Image) new Image(rl)
                .setSize(new V3(45, 45))
                .setOriginAndAlign(Relative.CENTER)
                .setTooltip("§a§l" + item.getLocalizedName());
        image.onLeftClick(e -> {
            close();

            new ModTransfer()
                    .writeInt(index)
                    .writeString(item.getName())
                    .writeInt(1)
                    .send("bss:slot_item_use");
        });

        return new CarvedRectangle(5, 0)
                .setOutline(0)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(50, 50))
                .addChild(image);
    }
}
