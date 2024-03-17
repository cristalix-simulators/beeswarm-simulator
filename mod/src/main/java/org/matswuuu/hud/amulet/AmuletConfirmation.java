package org.matswuuu.hud.amulet;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletConfirmation extends GuiScreen {
    final Text label = (Text) new Text()
            .setScale(new V3(1.2, 1.2))
            .setPos(new V3(0, -40))
            .setOriginAndAlign(Relative.TOP);

    final Text previousText = (Text) new Text()
            .setLineHeight(25)
            .setPos(new V3(20, 0))
            .setSize(new V3(200, 300))
            .setOriginAndAlign(Relative.LEFT);

    final Text newText = (Text) new Text()
            .setLineHeight(25)
            .setPos(new V3(-20, 0))
            .setSize(new V3(200, 300))
            .setOriginAndAlign(Relative.RIGHT);

    String type;

    public AmuletConfirmation() {
        val declineText = (Text) new Text("\uE0EC")
                .setOriginAndAlign(Relative.CENTER)
                .setPos(new V3(3, 0))
                .setScale(new V3(1.1, 1.1));

        val declineButton = new Button()
                .setOutline(0)
                .setSize(new V3(40, 40))
                .setScale(new V3(1.15, 1.15))
                .setPos(new V3(20, -20))
                .setColor(Palette.RED_LIGHT)
                .setTooltip("Оставить старый амулет")
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(declineText);
        declineButton.onLeftClick(e -> close());
        declineButton.onLeftClick(e ->
                new ModTransfer()
                        .writeString(type)
                        .send("bss:amulet_decline"));

        val acceptText = (Text) new Text("\uE0EB")
                .setOriginAndAlign(Relative.CENTER)
                .setPos(new V3(3, 0))
                .setScale(new V3(1.1, 1.1));

        val acceptButton = new Button()
                .setOutline(0)
                .setSize(new V3(40, 40))
                .setScale(new V3(1.15, 1.15))
                .setPos(new V3(-20, -20))
                .setColor(Palette.GREEN_LIGHT)
                .setTooltip("Экипировать новый амулет")
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .addChild(acceptText);
        acceptButton.onLeftClick(e -> close());
        acceptButton.onLeftClick(e ->
                new ModTransfer()
                        .writeString(type)
                        .send("bss:amulet_confirm"));

        val bgRectangle = new CarvedRectangle(2)
                .setSize(new V3(700, 420))
                .setColor(Palette.GREY_DARK.alpha(0.5))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(label, declineButton, acceptButton, previousText, newText);

        addChild(bgRectangle);

        ModTransfer.registerChannel("bss:amulet_menu", this::open);
    }

    private void open(ModTransfer data) {
        this.type = data.readString();
        label.setValue(data.readString());
        previousText.setValue(data.readString());
        newText.setValue(data.readString());

        open();
    }
}
