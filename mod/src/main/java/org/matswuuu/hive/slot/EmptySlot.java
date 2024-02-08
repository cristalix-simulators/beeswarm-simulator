package org.matswuuu.hive.slot;

import lombok.val;
import org.matswuuu.Item;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.LinkedHashMap;
import java.util.UUID;

public class EmptySlot extends SlotGui {
    public EmptySlot(ModTransfer data) {
        cancelButton.onLeftClick(e -> close());

        uuid = data.readUUID();

        CarvedRectangle bgRectangle = (CarvedRectangle) new CarvedRectangle(8)
                .setSize(new V3(200, 100))
                .setOrigin(Relative.CENTER)
                .setAlign(Relative.CENTER)
                .setColor(Palette.BLUE.alpha(0.28))
                .addChild(cancelButton);

        addChild(setItemButtons(data, bgRectangle));
    }
}
