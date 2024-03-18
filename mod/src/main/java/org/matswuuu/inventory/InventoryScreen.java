package org.matswuuu.inventory;


import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.Confirmation;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.ArrayList;
import java.util.Comparator;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreen extends GuiScreen {
    private static final int INVENTORY_KEY = 18;

    InventoryManager inventoryManager;
    VerticalScrollView<?> scrollView;

    public InventoryScreen(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;

        val label = new Text("Инвентарь")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        scrollView = (VerticalScrollView<?>) new VerticalScrollView<>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(600, 400))
                .setPos(new V3(10, 10))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.TOP);

        val bgRectangle = new CarvedRectangle(2)
                .setSize(new V3(635, 420))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(label, scrollView);

        addChild(bgRectangle);
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if ((code == 1) || (code == INVENTORY_KEY))
            this.close();
        else {
            val focusedElement = Enginex.getHoverController().getFocusedElement();
            if (focusedElement != null) focusedElement.keyPress(code);
        }
    }

    @Override
    public void open() {
        val items = inventoryManager.getItems(InventoryItem.Type.values());
        val flex = new Flex(LayoutPriority.HORIZONTAL, 600, 10);

        for (val item : items)
            flex.addChild(createItemRect(item));

        scrollView.clearChilds();
        scrollView.addChild(flex);

        super.open();
    }

    private AbstractElement createItemRect(InventoryItem item) {
        val name = item.getName();

        val text = new Text(String.valueOf(item.getAmount()))
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle(2, 0)
                .setSize(new V3(110, 30))
                .setColor(Palette.BLACK.alpha(0.55))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(text);

        val rl = ResourceLocation.of("minecraft", "mcpatcher/cit/" + name + ".png");
        val image = (Image) new Image(rl)
                .setSize(new V3(80, 80))
                .setPos(new V3(0, 7))
                .setOriginAndAlign(Relative.TOP)
                .setTooltip("§a§l" + item.getLocalizedName() + "\n\n" + item.getDescription());

        val itemRectangle = new CarvedRectangle(4, 0)
                .setSize(new V3(110, 125))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(image, textRectangle);

        if (item.getType() == InventoryItem.Type.USABLE) {
            image.onLeftClick(e ->
                    new Confirmation(a -> new ModTransfer()
                            .writeString(name)
                            .send("bss:usable_activate"),
                            "Использовать предмет?").open()
            );
        }

        return itemRectangle;
    }
}
