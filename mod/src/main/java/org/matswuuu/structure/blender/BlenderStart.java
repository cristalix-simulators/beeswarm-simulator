package org.matswuuu.structure.blender;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import lombok.var;
import org.matswuuu.utils.Amount;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.LinkedList;
import java.util.List;

public class BlenderStart extends BlenderBase {
    private final List<BlenderItem> items = new LinkedList<>();

    public BlenderStart(ModTransfer data) {
        closeButton.onLeftClick(e -> close());

        while (data.getBuffer().nioBuffer().limit() > 0) {
            val name = data.readString();
            val displayName = data.readString();
            val description = data.readString();
            val craftItems = data.readString().split("\\.");
            val craftValues = data.readString().split("\\.");
            val total = data.readInt();

            items.add(
                    new BlenderItem(name, displayName, description, craftItems, craftValues, total));
        }

        addChild(bgRectangle);
        setElements(items.get(0));
        open();
    }

    public void setElements(BlenderItem item) {
        bgRectangle.clearChilds();
        val index = items.indexOf(item);

        craftItemImage.setTexture(
                ResourceLocation.of("minecraft", "mcpatcher/cit/" + item.getName() + ".png"));
        nameText.setValue(item.getDisplayName());

        val description = new Text(item.getDescription())
                .setLineHeight(20)
                .setAutoSkip(200)
                .setScale(new V3(1.3, 1.3))
                .setSize(new V3(200, 200))
                .setPos(new V3(60, 80))
                .setOriginAndAlign(Relative.TOP);

        val ingredients = new Text("Ингредиенты")
                .setScale(new V3(1.15, 1.15))
                .setPos(new V3(30, 60))
                .setOriginAndAlign(Relative.LEFT);

        var layout = new HorizontalLayout(10)
                .setSize(new V3(600, 80))
                .setPos(new V3(0, 80))
                .setOriginAndAlign(Relative.LEFT);

        for (int i = 0; i < item.getCraftItems().length; i++) {
            val craftItem = item.getCraftItems()[i];
            val craftValue = item.getCraftValues()[i];

            val amountText = new Text(craftValue)
                    .setScale(new V3(1.1, 1.1))
                    .setOriginAndAlign(Relative.BOTTOM_RIGHT);

            val rl = ResourceLocation.of("minecraft", "mcpatcher/cit/" + craftItem + ".png");
            val image = new Image(rl)
                    .setSize(new V3(70, 70))
                    .setPos(new V3(30, 30))
                    .setOriginAndAlign(Relative.TOP_LEFT)
                    .addChild(amountText);

            layout.addChild(image);
        }

        val previousButton = new Button("\uE42F")
                .setOutline(0)
                .setScale(new V3(1.15, 1.15))
                .setPos(new V3(-130, 60))
                .setColor(Palette.BLUE)
                .setTooltip("Предыдущая страница")
                .setOriginAndAlign(Relative.BOTTOM);
        previousButton.onLeftClick(e -> scroll(index - 1));

        val nextButton = new Button("\uE430")
                .setOutline(0)
                .setScale(new V3(1.15, 1.15))
                .setPos(new V3(130, 60))
                .setColor(Palette.BLUE)
                .setTooltip("Следующая страница")
                .setOriginAndAlign(Relative.BOTTOM);
        nextButton.onLeftClick(e -> scroll(index + 1));

        val craftButton = new Button("Скрафтить")
                .setOutline(0)
                .setScale(new V3(1.15, 1.15))
                .setPos(new V3(0, 60))
                .setColor(Palette.GREEN)
                .setOriginAndAlign(Relative.BOTTOM);
        craftButton.onLeftClick(e -> craft(item));

        bgRectangle.addChild(label, craftItemImage, nameText, closeButton, description,
                ingredients, layout, previousButton, nextButton, craftButton);
    }

    private void scroll(int i) {
        var index = i;
        if (i == items.size()) index = 0;
        else if (i < 0) index = items.size() - 1;

        setElements(items.get(index));
    }

    private void craft(BlenderItem item) {
        close();

        val amountGui = new Amount(item.getTotal());

        amountGui.getConfirmButton().onLeftClick(e -> {
            if (amountGui.getInput().getText().isEmpty()) return;

            new ModTransfer()
                    .writeString(item.getName())
                    .writeInt(Integer.parseInt(amountGui.getInput().getText()))
                    .send("bss:blender_new");

            close();
        });

        amountGui.open();
    }
}
