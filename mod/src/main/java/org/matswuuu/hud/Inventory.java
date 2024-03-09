package org.matswuuu.hud;


import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import lombok.var;
import org.matswuuu.utils.Confirmation;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.HashSet;
import java.util.LinkedList;

public class Inventory extends GuiScreen {
    private static final int INVENTORY_KEY = 18;

    public Inventory(ModTransfer data) {
        val label = new Text("Инвентарь")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val flex = new Flex(LayoutPriority.HORIZONTAL, 600, 10);

        val scrollView = new VerticalScrollView<>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(600, 400))
                .setPos(new V3(10, 10))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.TOP)
                .addChild(flex);

        val bgRectangle  = new CarvedRectangle(2)
                .setSize(new V3(635, 420))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(label, scrollView);

        val items = new LinkedList<InventoryItem>();
        while (data.isReadable()) {
            val item = new InventoryItem(data.readString(), data.readString(), data.readString(),
                    data.readString(), data.readString());

            items.add(item);
        }

        for (val item : items)
            flex.addChild(createItemRect(item));

        addChild(bgRectangle);
    }

    public static AbstractElement createItemRect(InventoryItem item) {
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
                            .send(item.getChannel()),
                    "Использовать предмет?").open()
            );
        }

        return itemRectangle;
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
}
