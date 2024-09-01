package dev.matswuuu.beeswarm.screen.blender;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.element.shop.ItemElement;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.utils.ElementUtil;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlenderChoiceScreen extends GuiScreen {

    CarvedRectangle backgroundElement;
    List<BlenderItem> blenderItems;
    BlenderItem currentItem;

    private void scroll(int side) {
        val index = Math.min(Math.max(blenderItems.indexOf(currentItem) + side, 0), blenderItems.size() - 1);
        currentItem = blenderItems.get(index);

        getElementById("button-previous", Button.class)
                .setActive(index > 0);
        getElementById("button-next", Button.class)
                .setActive(index < blenderItems.size() - 1);

        getElementById("item-image", Image.class).setTexture(currentItem.getItemName());

        val characteristicsScroll = getElementById("characteristics-scroll");
        characteristicsScroll.clearChilds();
        for (val characteristic : currentItem.getCharacteristics()) {
            val text = new Text(characteristic).setScale(1.16);
            characteristicsScroll.addChild(text);
        }

        val itemLayout = getElementById("item-layout");
        itemLayout.clearChilds();
        for (val e : currentItem.getItemPrice().entrySet())
            itemLayout.addChild(new ItemElement(e.getKey(), e.getValue()));
    }

    public void initialize() {
        backgroundElement = getElementById("background-carved");
        val craftButton = getElementById("craft-button", Button.class);

        ElementUtil.updateButtonSize(craftButton);
        val buttonContainer = getElementById("button-container");
        val x = buttonContainer.getChilds().stream()
                .mapToDouble(v -> v.getSize().getX())
                .sum();
        buttonContainer.setSizeX(x + 28);

        craftButton.registerEvent(MouseLeftReleaseEvent.class, event -> {

        });

        getElementById("button-previous")
                .registerEvent(MouseLeftReleaseEvent.class, event -> scroll(-1));
        getElementById("button-next")
                .registerEvent(MouseLeftReleaseEvent.class, event -> scroll(1));
    }

    public boolean isLoaded() {
        return blenderItems != null;
    }

    @Override
    public void open() {
        currentItem = blenderItems.get(0);
        scroll(0);

        super.open();
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(0.5 + 0.5 * progress).setAlpha(progress));
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            val modal = getTopOpenedModal();
            if (modal != null) modal.close();

            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(1 - 0.5 * progress).setAlpha(1 - progress)
            ).onComplete(e -> super.close());
        }
    }

    @Override
    public GuiScreen clone() {
        return copy(new BlenderChoiceScreen());
    }

}
