package dev.matswuuu.beeswarm.mod.screen.blender;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.modal.AmountModal;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.json.JsonContext;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.i18n.I18n;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderSelectionScreen extends AnimatedGuiScreen<CarvedRectangle> {

    ItemService itemService = BeanInjector.getInstance().get(ItemService.class);
    AmountModal amountModal = new AmountModal();

    @NonFinal
    long amount = 1;

    public BlenderSelectionScreen() {
        amountModal.setCloseOnEsc(false);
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
                .setUpperCase(true)
                .setBold(true)
                .setValue(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));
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
            val item = itemService.getItem(ingredientName);

            val outlineColor = item == null || item.getAmount() < ingredientAmount ?
                    Palette.RED_LIGHT_62 : Palette.GREEN_LIGHT_62;
            val itemElement = new ItemElement(ingredientName, ingredientAmount);
            itemElement.getImageLayout().setOutlineColor(outlineColor);
            itemLayout.addChild(itemElement);
        }

        val total = itemPrice.entrySet().stream()
                .mapToLong(e -> {
                    val inventoryItem = itemService.getItem(e.getKey());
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
                    .setText(I18n.of("beeswarm.structure.blender.craft-n", NumberFormatter.formatNumber(amount)));
            updateSize();
        });
    }

    @Override
    public void fromJson(JsonContext jsonContext) {
        super.fromJson(jsonContext);
        rootElement = getElementById("background-carved");
        updateSize();
    }

    @Override
    public GuiScreen clone() {
        return copy(new BlenderSelectionScreen());
    }

}
