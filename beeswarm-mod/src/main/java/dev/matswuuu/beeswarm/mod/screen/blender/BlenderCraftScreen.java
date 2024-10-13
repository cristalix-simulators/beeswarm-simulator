package dev.matswuuu.beeswarm.mod.screen.blender;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.item.ItemManager;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.beeswarm.mod.utils.TimeFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.json.JsonContext;
import ru.cristalix.i18n.I18n;

import java.time.Duration;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlenderCraftScreen extends GuiScreen {

    private static final long TIME_PER_ITEM = Duration.ofMinutes(5).toMillis();

    final ItemManager itemManager = ManagerInjector.getInstance().get(ItemManager.class);

    CarvedRectangle backgroundElement;
    long timeStarted;
    String itemName;
    long amount;

    private void update() {
        getElementById("item-image", Image.class)
                .setTexture(itemName);
        getElementById("item-name-text", Text.class)
                .setValue(String.format(I18NPattern.ITEM_INVENTORY_LOCALIZED_NAME_PATTERN, itemName));
        getElementById("description-text", Text.class)
                .setValue(String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, itemName));

        val current = System.currentTimeMillis();
        val timeCompleted = current - timeStarted;
        getElementById("time-bar", ProgressBar.class)
                .setTimer(current - timeCompleted, current - timeCompleted + amount * TIME_PER_ITEM);
    }

    public boolean isLoaded() {
        return timeStarted != 0;
    }

    @Override
    public void open() {
        update();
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
    public void fromJson(JsonContext jsonContext) {
        super.fromJson(jsonContext);
        backgroundElement = getElementById("background-carved");

        val endButton = getElementById("end-button", Button.class);
        val endButtonX = ElementUtil.updateButtonSize(endButton).getX();
        endButton.registerEvent(ButtonActionEvent.class, event -> {
            close();
            timeStarted = 0;
            ModTransferManager.get().send(ModTransferChannel.BLENDER_END);
        });
        val speedButton = getElementById("speed-button", Button.class);
        val speedButtonX = ElementUtil.updateButtonSize(speedButton).getX();
        speedButton.registerEvent(ButtonActionEvent.class, event -> {
            close();
            timeStarted = 0;
            ModTransferManager.get().send(ModTransferChannel.BLENDER_SPEED);
        });

        getElementById("button-container").setSizeX(endButtonX + 28 + speedButtonX);

        val amountText = getElementById("amount-text", Text.class);
        val timeBar = getElementById("time-bar", ProgressBar.class);

        registerEvent(PostTickEvent.class, event -> {
            val timeCompleted = System.currentTimeMillis() - timeStarted;
            val timeLeft = amount * TIME_PER_ITEM - timeCompleted;

            if (timeLeft <= 0) {
                close();
                return;
            }

            val stringTimeLeft = TimeFormatter.ofMilliseconds(timeLeft)
                    .with(TimeFormatter.TimeField.DAY)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get("\uE0C4 ");
            timeBar.setText(stringTimeLeft);

            val done = timeCompleted / TIME_PER_ITEM;
            val left = amount - done;
            val ticket = itemManager.getItem("ticket");
            val active = ticket != null && ticket.getAmount() >= left;

            speedButton.setActive(active)
                    .setTooltip(active ?
                            I18n.of(I18N.BEESWARM_STRUCTURE_BLENDER_SPEED2, left) :
                            I18N.BEESWARM_STRUCTURE_BLENDER_NOT_ENOUGH_TICKET_TO_SPEED
                    );
            amountText.setValue(done + "/" + amount);
        });
    }

    @Override
    public GuiScreen clone() {
        return copy(new BlenderCraftScreen());
    }

}
