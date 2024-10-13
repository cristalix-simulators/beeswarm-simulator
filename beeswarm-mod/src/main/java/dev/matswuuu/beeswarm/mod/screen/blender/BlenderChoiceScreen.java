package dev.matswuuu.beeswarm.mod.screen.blender;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.item.ItemManager;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.json.JsonContext;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.color.Palette;

import java.util.List;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlenderChoiceScreen extends GuiScreen {

    ItemManager itemManager = ManagerInjector.getInstance().get(ItemManager.class);

    CarvedRectangle backgroundElement;
    List<BlenderItem> blenderItems;
    BlenderItem currentItem;

    private void scroll(int side) {
        val index = Math.min(Math.max(blenderItems.indexOf(currentItem) + side, 0), blenderItems.size() - 1);
        currentItem = blenderItems.get(index);

        val total = currentItem.getItemPrice().entrySet().stream()
                .mapToLong(e -> {
                    val inventoryItem = itemManager.getItem(e.getKey());
                    return inventoryItem == null ? 0 : inventoryItem.getAmount() / e.getValue();
                })
                .min()
                .orElse(0);
        getElementById("craft-button", Button.class)
                .setActive(total > 0)
                .setTooltip(total > 0 ?
                        null : new TooltipData("beeswarm.structure.blender.not-enough-items"));

        getElementById("button-previous", Button.class)
                .setEnabled(true)
                .setActive(index > 0);
        getElementById("button-next", Button.class)
                .setEnabled(true)
                .setActive(index < blenderItems.size() - 1);

        val itemName = currentItem.getItemName();
        getElementById("item-image", Image.class)
                .setTexture(itemName);
        getElementById("item-name-text", Text.class)
                .setValue(String.format(I18NPattern.ITEM_INVENTORY_LOCALIZED_NAME_PATTERN, itemName));
        getElementById("description-text", Text.class)
                .setValue(String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, itemName));

        val itemLayout = getElementById("item-layout", HorizontalLayout.class).clearChilds();
        for (val e : currentItem.getItemPrice().entrySet()) {
            val ingredientName = e.getKey();
            val ingredientAmount = e.getValue();
            val item = itemManager.getItem(ingredientName);

            val outlineColor = item == null || item.getAmount() < ingredientAmount ?
                    Palette.RED_LIGHT : Palette.GREEN_LIGHT;
            val itemElement = new ItemElement(ingredientName, ingredientAmount)
                    .setOutlineColor(outlineColor.alpha(0.62));
            itemLayout.addChild(itemElement);
        }
    }

    public boolean isLoaded() {
        return blenderItems != null;
    }

    public void open(int index) {
        currentItem = blenderItems.get(index);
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
    public void fromJson(JsonContext context) {
        super.fromJson(context);

        backgroundElement = getElementById("background-carved");
        val craftButton = getElementById("craft-button", Button.class);

        ElementUtil.updateButtonSize(craftButton);
        val buttonContainer = getElementById("button-container");
        val x = buttonContainer.getChilds().stream()
                .mapToDouble(v -> v.getSize().getX())
                .sum();
        buttonContainer.setSizeX(x + 28);

        craftButton.registerEvent(ButtonActionEvent.class, event -> {
            val jsonSerializer = Enginex.getJsonSerializer();
            val jsonContext = jsonSerializer.createEmptyContext();
            jsonContext.addComponent("blender-selection-screen", new BlenderSelectionScreen());
            val screen = (BlenderSelectionScreen)
                    jsonSerializer.fromJson("ui/blender/blender-selection-screen.json", jsonContext);

            screen.getElementById("cancel-button").registerEvent(MouseLeftReleaseEvent.class, __ ->
                    open(blenderItems.indexOf(currentItem))
            );
            screen.setItem(currentItem);

            super.close();
            screen.open();
        });

        getElementById("button-previous")
                .registerEvent(MouseLeftReleaseEvent.class, event -> scroll(-1));
        getElementById("button-next")
                .registerEvent(MouseLeftReleaseEvent.class, event -> scroll(1));
    }

    @Override
    public GuiScreen clone() {
        return copy(new BlenderChoiceScreen());
    }

}
