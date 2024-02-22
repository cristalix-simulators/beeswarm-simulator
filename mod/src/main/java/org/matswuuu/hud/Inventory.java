package org.matswuuu.hud;


import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class Inventory extends GuiScreen {
    public static AbstractElement label = new Text("Инвентарь")
            .setOriginAndAlign(Relative.TOP_LEFT)
            .setPos(new V3(0, -30));
    public static AbstractElement scrollView = new ScrollView<>()
            .setDisableBarOnInactive(true)
            .setColor(Palette.GREY_MIDDLE.alpha(0.5))
            .setSize(new V3(600, 400))
            .setPos(new V3(10, 10))
            .setOriginAndAlign(Relative.TOP);
    public static AbstractElement bgRectangle  = new CarvedRectangle(2)
            .setOriginAndAlign(Relative.CENTER)
            .setSize(new V3(635, 420))
            .setColor(Palette.GREY_DARK.alpha(0.3))
            .addChild(label, scrollView);

    static {
        var layout = new HorizontalLayout(10)
                .setSize(new V3(600, 50));

        for (int i = 1; i < 55; i++) {
            if (i % 6 == 0) {
                scrollView.addChild(layout);
                layout = new HorizontalLayout(10)
                        .setSize(new V3(800, 50));
            }

            layout.addChild(createItemRect(i));
        }
    }

    public Inventory() {
        addChild(bgRectangle);
    }

    public static CarvedRectangle createItemRect(int amount) {
        val rl = ResourceLocation.of("minecraft", "mcpatcher/cit/items/blueberry.png");
        val image = (Image) new Image(rl)
                .setSize(new V3(80, 80))
                .setPos(new V3(0, 7))
                .setOriginAndAlign(Relative.TOP);

        val text = new Text(String.valueOf(amount))
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle(2, 0)
                .setSize(new V3(110, 30))
                .setColor(Palette.BLACK.alpha(0.55))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(text);

        return (CarvedRectangle) new CarvedRectangle(4, 0)
                .setSize(new V3(110, 125))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(image, textRectangle);
    }
}
