package org.matswuuu;


import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class Inventory extends GuiScreen {
    public Inventory() {
        val text = new Text("Инвентарь")
                .setSize(new V3(208, 16))
                .setPos(new V3(0, -30));

        val bgCarved = new CarvedRectangle(2)
                .setOriginAndAlign(Relative.CENTER)
                .setSize(new V3(600, 350))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .addChild(text);

        val view = new ScrollView<>()
                .setDisableBarOnInactive(true)
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setSize(new V3(600, 288))
                .setPos(new V3(14, 14));

        val horizontalLayout = new HorizontalLayout(10)
                .setSize(new V3(800, 50));

        for (int i = 0; i < 9; i ++) {
            val button = new Button(ButtonColor.GREY)
                    .setHoverColor(Palette.WHITE.alpha(0.5))
                    .setSize(new V3(50, 50));

            horizontalLayout.addChild(button);
        }

        view.addChild(horizontalLayout);
        bgCarved.addChild(view);

        Enginex.getTextureManager().loadTextureFromUrl(
                "https://storage.c7x.dev/falmer/test_ui/image0.png",
                "textures/test_ui/image0.png",
                "c891ae3deae19b95e50ad0200341ccd2b131d47b"
        );

        val image = (Image) new Image("textures/test_ui/image0.png")
                .setSize(new V3(75, 75))
                .setPos(new V3(0, 5))
                .setOriginAndAlign(Relative.TOP);

        val textRectangle = new CarvedRectangle()
                .setSize(new V3(110, 30))
                .setColor(Palette.BLACK)
                .setOriginAndAlign(Relative.BOTTOM);

        val itemRectangle = new CarvedRectangle(5)
                .setSize(new V3(110, 120))
                .setColor(Palette.BLUE)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(image, textRectangle);

        addChild(itemRectangle);
    }
}
