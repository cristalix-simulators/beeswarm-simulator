package org.matswuuu.hive.slot;

import lombok.val;
import org.matswuuu.Item;
import org.matswuuu.Utils;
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
        val items = new LinkedHashMap<String, Integer>();

        while (true) {
            try {
                String itemName = data.readString();
                double amount = data.readDouble();

                items.put(itemName, (int) amount);
            } catch (Exception ignore) {
                break;
            }
        }

        int count = 0;
        for (int y = 50; y < 50 + 70 * 3; y += 70) {
            for (int x = 230; x < 230 + 70 * 5; x += 70) {
                if (count == items.size()) break;

                String itemName = (String) items.keySet().toArray()[count];

                Item item;
                try {
                    item = Item.valueOf(itemName);
                } catch (Exception ignore) {
                    continue;
                }

                Image imageButton = new Image();
                Button button = (Button) new Button(ButtonColor.BLUE)
                        .setSize(new V3(60, 60))
                        .setPos(new V3(x, y))
                        .setTooltip(item.getName())
                        .addChild(imageButton);

                button.onLeftClick(e -> clickHiveItem(uuid, item, items.get(itemName)));

                bgRectangle.addChild(button);
                count++;
            }
        }

        return bgRectangle;
    }

    private void clickHiveItem(UUID uuid, Item item, int amount) {
        close();

        GuiScreen amountScreen = new GuiScreen();

        Button confirmButton = (Button) new Button("Подтвердить", ButtonColor.GREEN)
                .setSize(new V3(250, 40))
                .setPos(new V3(0, -15))
                .setOrigin(Relative.BOTTOM)
                .setAlign(Relative.BOTTOM);

        CarvedRectangle bgRectangle = (CarvedRectangle) new CarvedRectangle(8)
                .setSize(new V3(400, 150))
                .setOrigin(Relative.CENTER)
                .setAlign(Relative.CENTER)
                .setColor(Palette.BLUE.alpha(0.28))
                .addChild(cancelButton, confirmButton);

        if (item.getType() == Item.Type.TREAT) {
            Input input = (Input) new Input()
                    .setFilter("0123456789")
                    .setPlaceHolder("Количество §c(" + amount + ")")
                    .setSize(new V3(250, 40))
                    .setPos(new V3(0, 30))
                    .setOrigin(Relative.TOP)
                    .setAlign(Relative.TOP);

            input.onTextChange((e, text) -> {
                if (text.startsWith("0")) e.setText("1");
                if (!text.isEmpty() && Integer.parseInt(text) > amount)
                    e.setText(String.valueOf(amount));
            });

            confirmButton.onLeftClick(e -> {
                if (input.getText().isEmpty()) return;

                close();
                SlotGui.useHiveItem(uuid, item, Integer.parseInt(input.getText()));
            });

            bgRectangle.addChild(input);
        } else {
            confirmButton.onLeftClick(e -> {
                close();
                SlotGui.useHiveItem(uuid, item, 1);
            });
        }

        amountScreen.addChild(bgRectangle);
        amountScreen.open();
    }

    public static void useHiveItem(UUID uuid, Item item, int amount) {
        new ModTransfer()
                .writeUUID(uuid)
                .writeString(item.name())
                .writeInt(amount)
                .send("beeswarm:hive_item");
    }
}
