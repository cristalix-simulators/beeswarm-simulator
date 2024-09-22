package dev.matswuuu.beeswarm.element.modal;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConfirmationModal extends GuiModal {

    Text textElement;

    @NonFinal
    Runnable onAccept;

    public ConfirmationModal() {
        val confirmButton = new Button("beeswarm.util.confirm", ButtonColor.GREEN)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setSize(new V3(188, 38))
                .setPos(new V3(12, -12));
        confirmButton.registerEvent(ButtonActionEvent.class, event -> {
            onAccept.run();
            close();
        });

        val cancelButton = new Button("beeswarm.util.deny", ButtonColor.RED)
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .setSize(new V3(188, 38))
                .setPos(new V3(-12, -12));
        cancelButton.registerEvent(ButtonActionEvent.class, event -> close());

        textElement = new Text()
                .setLineHeight(24)
                .setAutoSkip(300)
                .setScale(1.24)
                .setSize(new V3(350, 94))
                .setPos(new V3(0, 24))
                .setOriginAndAlign(Relative.TOP);

        val backgroundElement = new CarvedRectangle()
                .setSize(new V3(428, 168))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(confirmButton, cancelButton, textElement);

        addChild(backgroundElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.25, (element, progress) ->
                backgroundElement.setScale(0.5 + 0.5 * progress));
        setCloseAnimation(0.25, (element, progress) ->
                backgroundElement.setScale(1 - 0.5 * progress));
    }

    public void open(String text, Runnable onAccept) {
        textElement.setValue(text);
        this.onAccept = onAccept;
        super.open();
    }

}
