package org.matswuuu.hive.slot;

import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

public class BeeSlot extends SlotGui {
    public BeeSlot(ModTransfer data) {
        cancelButton.onLeftClick(e -> close());

        uuid = data.readUUID();
        val typeName = data.readString();
        val name = data.readString();

        Enginex.getTextureManager().loadTextureFromUrl(
                "https://storage.c7x.dev/falmer/test_ui/image0.png",
                "textures/test_ui/image0.png",
                "c891ae3deae19b95e50ad0200341ccd2b131d47b"
        );

        val beeImage = (Image) new Image("textures/test_ui/image0.png")
                .setSize(new V3(130, 130))
                .setPos(new V3(20, 20))
                .setOrigin(Relative.TOP_LEFT)
                .setAlign(Relative.TOP_LEFT);

//        val beeTypeText = (Text) new Text("§7Тип: §c" + typeName)
//                .setLineHeight(25)
//                .setOrigin(Relative.TOP_LEFT)
//                .setAlign(Relative.TOP_LEFT)
//                .setPos(new V3(20, 20));

        val text = new String[]{
                "§7Урон: §c" + data.readInt(),
                "§7Добыча: §c" + data.readInt(),
                "§7Конвертация: §c" + data.readInt(),
                "§7Уровень: §c" + data.readInt(),
                "§7Насыщенность: \n§c" + data.readDouble(),
                "§7Одарённая: §c" + (data.readBoolean() ? "да" : "нет")
        };
        val beeInfoText = (Text) new Text(text)
                .setLineHeight(25)
                .setPos(new V3(20, -40))
                .setOrigin(Relative.BOTTOM_LEFT)
                .setAlign(Relative.BOTTOM_LEFT);

        val bgRectangle = (CarvedRectangle) new CarvedRectangle(8)
                .setSize(new V3(600, 370))
                .setOrigin(Relative.CENTER)
                .setAlign(Relative.CENTER)
                .setColor(Palette.BLUE.alpha(0.28))
                .addChild(cancelButton, beeImage, beeInfoText, beeInfoText);

        addChild(setItemButtons(data, bgRectangle));
    }
}
