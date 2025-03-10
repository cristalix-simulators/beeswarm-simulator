package dev.matswuuu.beeswarm.mod.screen.blender;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.beeswarm.mod.utils.TimeFormatter;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.json.JsonContext;
import ru.cristalix.i18n.I18n;

import java.time.Duration;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlenderCraftScreen extends AnimatedGuiScreen<CarvedRectangle> {

    private static final long TIME_PER_ITEM = Duration.ofMinutes(5).toMillis();

    final ItemService itemService = BeanInjector.getInstance().get(ItemService.class);

    long timeStarted;
    String itemName;
    long amount;

    private void update() {
        getElementById("item-image", Image.class)
                .setTexture(itemName);
        getElementById("item-name-text", Text.class)
                .setUpperCase(true)
                .setBold(true)
                .setValue(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));
        getElementById("description-text", Text.class)
                .setValue(String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, itemName));

        val current = TimeUtil.millis();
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
    }

    @Override
    public void fromJson(JsonContext jsonContext) {
        super.fromJson(jsonContext);
        rootElement = getElementById("background-carved");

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
            val ticket = itemService.getItem("ticket");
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
