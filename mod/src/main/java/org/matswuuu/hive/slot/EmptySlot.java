package org.matswuuu.hive.slot;

import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

public class EmptySlot extends SlotGui {
    public EmptySlot(ModTransfer data) {
        cancelButton.onLeftClick(e -> close());

        uuid = data.readUUID();

        val bgRectangle = (CarvedRectangle) new CarvedRectangle(8)
                .setSize(new V3(200, 100))
                .setOrigin(Relative.CENTER)
                .setAlign(Relative.CENTER)
                .setColor(Palette.BLUE.alpha(0.28))
                .addChild(cancelButton);

        addChild(setItemButtons(data, bgRectangle));
    }
}
