package dev.matswuuu.beeswarm.mod.screen.blender;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.modal.AmountModal;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.item.ItemManager;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.beeswarm.mod.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.json.JsonContext;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.i18n.I18n;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderSelectionScreen extends GuiScreen {

    ItemManager itemManager = ManagerInjector.getInstance().get(ItemManager.class);
    AmountModal amountModal = new AmountModal();

    @NonFinal
    CarvedRectangle backgroundElement;

    @NonFinal
    long amount = 1;

    public BlenderSelectionScreen() {
        addModal(amountModal);
    }

    private void updateSize() {
        val craftButton = getElementById("craft-button", Button.class);
        val craftButtonX = ElementUtil.updateButtonSize(craftButton).getX();
        val cancelButton = getElementById("cancel-button", Button.class);
        val cancelButtonX = ElementUtil.updateButtonSize(cancelButton).getX();
        getElementById("button-container").setSizeX(cancelButtonX + 28 + craftButtonX);
    }

    public void setItem(BlenderItem blenderItem) {
        val itemPrice = blenderItem.getItemPrice();

        val itemName = blenderItem.getItemName();
        getElementById("item-image", Image.class)
                .setTexture(itemName);
        getElementById("item-name-text", Text.class)
                .setValue(String.format(I18NPattern.ITEM_INVENTORY_LOCALIZED_NAME_PATTERN, itemName));
        getElementById("description-text", Text.class)
                .setValue(String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, itemName));
        getElementById("craft-button").registerEvent(MouseLeftReleaseEvent.class, event -> {
            close();
            ModTransferManager.get().send(ModTransferChannel.BLENDER_CRAFT_START, itemName, amount);
        });

        val itemLayout = getElementById("item-layout", HorizontalLayout.class);
        for (val e : itemPrice.entrySet()) {
            val ingredientName = e.getKey();
            val ingredientAmount = e.getValue();
            val item = itemManager.getItem(ingredientName);

            val outlineColor = item == null || item.getAmount() < ingredientAmount ?
                    Palette.RED_LIGHT : Palette.GREEN_LIGHT;
            val itemElement = new ItemElement(ingredientName, ingredientAmount)
                    .setOutlineColor(outlineColor.alpha(0.62));
            itemLayout.addChild(itemElement);
        }

        val total = itemPrice.entrySet().stream()
                .mapToLong(e -> {
                    val inventoryItem = itemManager.getItem(e.getKey());
                    return inventoryItem == null ? 0 : inventoryItem.getAmount() / e.getValue();
                })
                .min()
                .orElse(0);
        amountModal.open(total, amount -> {
            this.amount = amount;

            for (val e : itemPrice.entrySet()) {
                getElementById(e.getKey() + "-carved", ItemElement.class)
                        .updateAmount(amount * e.getValue());
            }

            getElementById("craft-button", Button.class)
                    .setText(I18n.of("beeswarm.structure.blender.craft-n", Utils.formatNumber(amount)));
            updateSize();
        });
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
    public void fromJson(JsonContext jsonContext) {
        super.fromJson(jsonContext);
        backgroundElement = getElementById("background-carved");
        updateSize();
    }

    @Override
    public GuiScreen clone() {
        return copy(new BlenderSelectionScreen());
    }

}
