package dev.matswuuu.beeswarm.structure.blender.screen;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import dev.matswuuu.sprukkit.structure.blender.BlenderItem;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.elements.AmountScreen;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderStartScreen extends GuiScreen {

    Image itemImage = new Image();
    Text itemNameText = new Text();
    Button buyButton = new Button("beeswarm.structure.blender.craft", ButtonColor.GREEN);
    HorizontalLayout costLayout = new HorizontalLayout(10);
    List<BlenderItem> items;

    @NonFinal
    int currentIndex;

    public BlenderStartScreen(List<BlenderItem> items) {
        this.items = items;

        itemImage.setSize(new V3(115, 115))
                .setPos(new V3(30, 30))
                .setOriginAndAlign(Relative.LEFT);

        itemNameText.setScale(new V3(1.5, 1.5))
                .setPos(new V3(0, 20))
                .setOriginAndAlign(Relative.TOP);

        val costText = new Text("beeswarm.structure.blender.ingredients")
                .setPos(new V3(-60, -30))
                .setOriginAndAlign(Relative.RIGHT);
        costLayout.setPos(new V3(-30, 30))
                .setOriginAndAlign(Relative.RIGHT);

        val previousButton = new Button("\uE42F")
                .setSize(new V3(50, 30))
                .setPos(new V3(-110, 50))
                .setOriginAndAlign(Relative.BOTTOM);
        previousButton.onLeftClick(e -> scroll(-1));
        val nextButton = new Button("\uE430")
                .setSize(new V3(50, 30))
                .setPos(new V3(110, 50))
                .setOriginAndAlign(Relative.BOTTOM);
        nextButton.onLeftClick(e -> scroll(1));
        buyButton.setSize(new V3(150, 30))
                .setPos(new V3(0, 50))
                .setOriginAndAlign(Relative.BOTTOM);
        buyButton.onLeftClick(e -> {
            val item = items.get(currentIndex);
            new AmountScreen(item.getMax(), (e1, amount) ->
                    new AdvancedModTransfer()
                            .writeString(item.getName())
                            .writeInt(amount)
                            .send("bss:blender_start")
            ).open();
        });

        val bgRectangle = new CarvedRectangle(5)
                .setSize(new V3(550, 290))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(itemNameText, itemImage, costText, costLayout,
                        previousButton, nextButton, buyButton);

        update();

        addChild(bgRectangle);
    }

    private void scroll(int index) {
        currentIndex += index;
        val lastIndex = items.size() - 1;

        if (currentIndex < 0) currentIndex = lastIndex;
        else if (currentIndex > lastIndex) currentIndex = 0;

        update();
    }

    private void update() {
        val item = items.get(currentIndex);

        buyButton.setActive(item.getMax() > 0);
        itemImage.setTexture(ResourceLocation.of(item.getName()))
                .setTooltip(item.getDescription());
        itemNameText.setValue(item.getLocalizedName());

        costLayout.clearChilds();
        for (val e : item.getCost().entrySet()) {
            val amountText = new Text(String.valueOf(e.getValue()))
                    .setScale(new V3(1.3, 1.3))
                    .setOriginAndAlign(Relative.BOTTOM_RIGHT);

            val image = new Image(e.getKey())
                    .setSize(new V3(70, 70))
                    .addChild(amountText);

            costLayout.addChild(image);
        }
    }

}
