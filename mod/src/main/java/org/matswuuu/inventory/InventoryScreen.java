package org.matswuuu.inventory;


import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.matswuuu.utils.Confirmation;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreen extends GuiScreen {
    public static final int INVENTORY_KEY = Keyboard.KEY_E;

    VerticalScrollView<?> scrollView;
    CarvedRectangle statsBgRectangle;

    public InventoryScreen() {
        val label = new Text("Инвентарь")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        scrollView = (VerticalScrollView<?>) new VerticalScrollView<>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(600, 400))
                .setPos(new V3(10, 10))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.TOP);

        val inventoryBgRectangle = new CarvedRectangle(2)
                .setSize(new V3(635, 420))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(label, scrollView);

        statsBgRectangle = (CarvedRectangle) new CarvedRectangle(2)
                .setPos(new V3(-50, 10))
                .setSize(new V3(500, 900))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .setOriginAndAlign(Relative.RIGHT);

        addChild(inventoryBgRectangle, statsBgRectangle);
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

    public void open(List<InventoryItem> items, Text text) {
        val flex = new Flex(LayoutPriority.HORIZONTAL, 600, 10);

        for (val item : items)
            flex.addChild(createItemRect(item));

        scrollView.clearChilds();
        scrollView.addChild(flex);

        statsBgRectangle.clearChilds();
        statsBgRectangle.addChild(text);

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

        if (item.isUsable()) {
            image.onLeftClick(e ->
                    new Confirmation(a -> new ModTransfer()
                            .writeString(name)
                            .send("bss:usable_activate"),
                            "Использовать предмет?").open()
            );
        }

        // TODO:
        //  Create a menu in which the player could enable auto repeat.
        //  Open it if the player holds a left shift key and presses a left button

        return itemRectangle;
    }
}
