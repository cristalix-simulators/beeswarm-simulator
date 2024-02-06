package org.matswuuu.hive.slot;

import dev.xdark.clientapi.entity.EntityLiving;
import dev.xdark.clientapi.resource.ResourceLocation;
import dev.xdark.clientapi.texture.Texture;
import javafx.beans.binding.When;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.TextureManager;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.ArrayList;
import java.util.List;

public class SlotGui extends GuiScreen {
    private static final Button cancelButton = (Button) new Button("Закрыть", ButtonColor.RED)
            .setSize(new V3(250, 40))
            .setPos(new V3(0, -15))
            .setOrigin(Relative.BOTTOM)
            .setAlign(Relative.BOTTOM);

    private static final CarvedRectangle bgRectangle = (CarvedRectangle) new CarvedRectangle(8)
            .setSize(new V3(600, 370))
            .setOrigin(Relative.CENTER)
            .setAlign(Relative.CENTER)
            .setColor(Palette.BLUE.alpha(0.28))
            .addChild(cancelButton);

    public SlotGui(ModTransfer data) {
        cancelButton.onLeftClick(e -> close());

        Enginex.getTextureManager().loadTextureFromUrl(
                "https://storage.c7x.dev/falmer/test_ui/image0.png",
                "textures/test_ui/image0.png",
                "c891ae3deae19b95e50ad0200341ccd2b131d47b"
        );

        Image beeImage = (Image) new Image("textures/test_ui/image0.png")
                .setSize(new V3(150, 150))
                .setPos(new V3(20, 20))
                .setOrigin(Relative.TOP_LEFT)
                .setAlign(Relative.TOP_LEFT);

        String type = data.readString();

        String typeName = data.readString();
        Text beeTypeText = (Text) new Text("§7Тип: §c" + typeName)
                .setOrigin(Relative.TOP_LEFT)
                .setAlign(Relative.TOP_LEFT)
                .setPos(new V3(20, 20));
        beeTypeText.setLineHeight(25);

        String[] text = new String[]{
                "§7Урон: §c" + data.readInt(),
                "§7Добыча: §c" + data.readInt(),
                "§7Конвертация: §c" + data.readInt(),
                "§7Уровень: §c" + data.readInt(),
                "§7Насыщенность: \n§c" + data.readDouble(),
                "§7Одарённая: §c" + (data.readBoolean() ? "да" : "нет")
        };
        Text beeInfoText = (Text) new Text(text)
                .setOrigin(Relative.BOTTOM_LEFT)
                .setAlign(Relative.BOTTOM_LEFT)
                .setPos(new V3(20, -80));
        beeInfoText.setLineHeight(25);

        List<String> items = new ArrayList<>();

        int count = 0;
        for (int x = 230; x < 230 + 70 * 5; x += 70) {
            for (int y = 50; y < 50 + 70 * 3; y += 70) {
                Image imageButton = new Image();

                Button button = (Button) new Button(ButtonColor.BLUE)
                        .setSize(new V3(60, 60))
                        .setPos(new V3(x, y))
                        .addChild(imageButton);

                bgRectangle.addChild(button);
            }
        }

        val a = data.getBuffer().nioBuffer().asCharBuffer().array();
        Enginex.sendChatMessage(a);

        addChild(bgRectangle);
        bgRectangle.addChild(beeInfoText, beeInfoText);
    }
}
