package dev.matswuuu.beeswarm.structure.blender.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.data.structure.blender.BlenderItem;
import dev.matswuuu.beeswarm.data.structure.blender.BlenderRecipe;
import dev.matswuuu.beeswarm.element.ConfirmationModal;
import dev.matswuuu.beeswarm.util.TimeFormatter;
import dev.matswuuu.beeswarm.util.Humanizer;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

public class BlenderCraftingMenu extends AnimatedGuiScreen<VerticalLayout> {

    public BlenderCraftingMenu(String structureName,
                               BlenderItem craftingItem,
                               BlenderRecipe recipe) {
        val itemName = recipe.getItemName();
        val itemNameText = new Text(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName))
                .setScale(1.24)
                .setOriginAndAlign(Relative.TOP);
        val itemImage = new Image()
                .setSize(new V3(144, 144));
        ImageUtil.setTexture(itemImage, itemName);

        val doneText = new Text();
        val timeLeftText = new Text();
        val textLayout = new VerticalLayout()
                .setSpacing(8)
                .addChild(doneText, timeLeftText);

        val confirmationModal = new ConfirmationModal(this);

        val amount = craftingItem.getAmount();
        val startTime = craftingItem.getTimeStarted();
        val itemCraftingTime = recipe.getCraftTime().toMillis();

        val cancelButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_CANCEL)
                .setButtonColor(ButtonColor.RED);
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            close();
            ModTransferManager.get().send(MessageChannel.BLENDER_STOP, structureName);
        });
        val speedButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_SPEED)
                .setButtonColor(ButtonColor.ORANGE);
        speedButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val current = TimeUtil.millis();
            val done = (current - startTime) / itemCraftingTime;
            val required = (int) (amount - done);
            val speedTooltip = Humanizer.of(required)
                    .key1(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_SPEED_CONFIRMATION_1X)
                    .key2(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_SPEED_CONFIRMATION_2X)
                    .key3(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_SPEED_CONFIRMATION_5X)
                    .get();

            confirmationModal.open(I18n.of(speedTooltip, required), () -> {
                close();
                ModTransferManager.get().send(MessageChannel.BLENDER_SPEED, structureName);
            });
        });
        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(cancelButton, speedButton);

        rootElement = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(itemNameText, itemImage, textLayout, buttonLayout);

        addChild(rootElement);
        addModal(confirmationModal);

        registerEvent(PreTickEvent.class, event -> {
            val current = TimeUtil.millis();
            val done = (current - startTime) / itemCraftingTime;
            doneText.setValue(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_DONE, done, amount));

            val timeLeft = startTime + itemCraftingTime * amount - current;
            if (timeLeft <= 1_000) close();

            val stringTimeLeft = TimeFormatter.ofMilliseconds(timeLeft)
                    .with(TimeFormatter.TimeField.YEAR)
                    .with(TimeFormatter.TimeField.MONTH)
                    .with(TimeFormatter.TimeField.DAY)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            timeLeftText.setValue(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_TIME_LEFT, stringTimeLeft));

            val required = (int) (amount - done);
            val speedTooltip = Humanizer.of(required)
                    .key1(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_SPEED_TOOLTIP_1X)
                    .key2(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_SPEED_TOOLTIP_2X)
                    .key3(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_SPEED_TOOLTIP_5X)
                    .get();
            speedButton.setTooltip(I18n.of(speedTooltip, required));
        });
        rootElement.registerEvent(LayoutRescaleEvent.class, event -> {
            val x = (rootElement.getSize().getX() - 14 - 28) / 2;
            cancelButton.setSizeX(x);
            speedButton.setSizeX(x);
        });
    }

}
