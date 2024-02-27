package org.matswuuu.hud;


import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import lombok.var;
import org.matswuuu.utils.Confirmation;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

public class Inventory extends GuiScreen {
    private static final int INVENTORY_KEY = 18;

    public Inventory(ModTransfer data) {
        val label = new Text("Инвентарь")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val scrollView = new VerticalScrollView<>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(600, 400))
                .setPos(new V3(10, 10))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.TOP);

        val bgRectangle  = new CarvedRectangle(2)
                .setSize(new V3(635, 420))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(label, scrollView);

        var layout = new HorizontalLayout(10)
                .setSize(new V3(600, 50));
        var i = 1;

        while (data.getBuffer().nioBuffer().limit() > 0) {
            if (i % 6 == 0) {
                layout = new HorizontalLayout(10)
                        .setSize(new V3(800, 50));
            }

            layout.addChild(createItemRect(data.readString(), data.readString(),
                    data.readString(), data.readString(), data.readBoolean()));
            if (!scrollView.getChilds().contains(layout)) scrollView.addChild(layout);

            i++;
        }

        addChild(bgRectangle);
        setKeyPress(this);

        open();
    }

    public static AbstractElement createItemRect(String item, String amount, String name, String description, boolean usable) {
        val text = new Text(amount)
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle(2, 0)
                .setSize(new V3(110, 30))
                .setColor(Palette.BLACK.alpha(0.55))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(text);

        val rl = ResourceLocation.of("minecraft", "mcpatcher/cit/" + item + ".png");
        val image = (Image) new Image(rl)
                .setSize(new V3(80, 80))
                .setPos(new V3(0, 7))
                .setOriginAndAlign(Relative.TOP)
                .setTooltip("§a§l" + name + "\n\n" + description);

        val itemRectangle = new CarvedRectangle(4, 0)
                .setSize(new V3(110, 125))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(image, textRectangle);

        if (usable) {
            image.onLeftClick(e ->
                    new Confirmation(a -> new ModTransfer()
                            .writeString(item)
                            .send("beeswarm:use_inv"),
                    "Использовать предмет?").open()
            );
        }

        return itemRectangle;
    }

    private void setKeyPress(AbstractElement element) {
        element.onKeyPress(this::closeInventory);
        element.getChilds().forEach(this::setKeyPress);
    }

    private void closeInventory(AbstractElement element, int key) {
        if (key != INVENTORY_KEY) return;
        close();
    }
}
