package org.matswuuu.hive.slot;

import kotlin.Triple;
import lombok.val;
import org.matswuuu.Mod;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.*;

public abstract class SlotGui extends GuiScreen {
    protected UUID uuid;

    protected static final Button cancelButton = (Button) new Button("\uE0EC", ButtonColor.RED)
            .setSize(new V3(40, 40))
            .setPos(new V3(-15, -15))
            .setOrigin(Relative.BOTTOM_RIGHT)
            .setAlign(Relative.BOTTOM_RIGHT);

    static {
        cancelButton.getText()
                .setPos(new V3(3, 2))
                .setOrigin(Relative.CENTER)
                .setAlign(Relative.CENTER);
    }

    protected CarvedRectangle setItemButtons(ModTransfer data, CarvedRectangle bgRectangle) {
        val items = new LinkedList<Triple<String, String, Integer>>();

        while (data.getBuffer().nioBuffer().limit() > 0) {
            val item = data.readString();
            val itemName = data.readString();
            val amount = data.readInt();

            items.add(new Triple<>(item, itemName, amount));
        }

        int count = 0;
        for (int y = 50; y < 50 + 70 * 3; y += 70) {
            for (int x = 230; x < 230 + 70 * 5; x += 70) {
                if (count == items.size()) break;

                val itemData = items.get(count);

                val imageButton = new Image();
                val button = (Button) new Button(ButtonColor.BLUE)
                        .setSize(new V3(60, 60))
                        .setPos(new V3(x, y))
                        .setTooltip(itemData.getSecond())
                        .addChild(imageButton);

                button.onLeftClick(e ->
                        clickHiveItem(uuid, itemData.getFirst(), itemData.getThird()));

                bgRectangle.addChild(button);
                count++;
            }
        }

        return bgRectangle;
    }

    private void clickHiveItem(UUID uuid, String item, int max) {
        close();

        val confirmButton = (Button) new Button("Подтвердить", ButtonColor.GREEN)
                .setSize(new V3(250, 40))
                .setPos(new V3(0, -15))
                .setOrigin(Relative.BOTTOM)
                .setAlign(Relative.BOTTOM);

        val bgRectangle = (CarvedRectangle) new CarvedRectangle(8)
                .setSize(new V3(400, 150))
                .setOrigin(Relative.CENTER)
                .setAlign(Relative.CENTER)
                .setColor(Palette.BLUE.alpha(0.28))
                .addChild(cancelButton, confirmButton);

        val input = (Input) new Input()
                .setFilter("0123456789")
                .setPlaceHolder("Количество §c(" + max + ")")
                .setSize(new V3(250, 40))
                .setPos(new V3(0, 30))
                .setOrigin(Relative.TOP)
                .setAlign(Relative.TOP);

        input.onTextChange((e, text) -> {
            if (text.startsWith("0")) e.setText("1");
            if (!text.isEmpty() && Integer.parseInt(text) > max)
                e.setText(String.valueOf(max));
        });

        confirmButton.onLeftClick(e -> {
            if (input.getText().isEmpty()) return;

            close();

            new ModTransfer()
                    .writeUUID(uuid)
                    .writeString(item)
                    .writeInt(Integer.parseInt(input.getText()))
                    .send("beeswarm:hive_item");
        });

        bgRectangle.addChild(input);

        val amountScreen = (GuiScreen) new GuiScreen().addChild(bgRectangle);
        amountScreen.open();
    }
}
