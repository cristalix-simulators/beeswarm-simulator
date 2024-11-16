package dev.matswuuu.beeswarm.mod.element.modal;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.utils.CooldownUtil;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConfirmationModal extends GuiModal {

    Text textElement;
    AbstractButton<?> confirmButton;
    AbstractButton<?> cancelButton;
    CarvedRectangle backgroundElement;

    @NonFinal
    Runnable onAccept;
    @NonFinal
    @Setter
    String cooldownId = "confirmation-modal";

    public ConfirmationModal() {
        textElement = new Text()
                .setAutoSkip(300)
//                .setScale(1.16)
                .setSize(new V3(350, 94))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP);

        confirmButton = new MaterialButton(I18N.BEESWARM_UTIL_YES_FIRST_CAPITAL_LETTER, ButtonColor.GREEN)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setSize(new V3(textElement.getSize().getX() / 2 - 5, 38))
                .setPos(new V3(12, -12));
        confirmButton.registerEvent(ButtonActionEvent.class, event -> {
            close();

            if (!CooldownUtil.isOnCooldown(cooldownId)) {
                CooldownUtil.setOnCooldown(cooldownId, 1, TimeUnit.SECONDS);
                onAccept.run();
            }
        });

        cancelButton = new MaterialButton(I18N.BEESWARM_UTIL_NO_FIRST_CAPITAL_LETTER, ButtonColor.RED)
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .setSize(new V3(textElement.getSize().getX() / 2 - 5, 38))
                .setPos(new V3(-12, -12));
        cancelButton.registerEvent(ButtonActionEvent.class, event -> close());

        backgroundElement = new CarvedRectangle()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(confirmButton, cancelButton, textElement);

        addChild(backgroundElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.15, (element, progress) ->
                backgroundElement.setScale(0.5 + 0.5 * progress));
        setCloseAnimation(0.15, (element, progress) ->
                backgroundElement.setScale(1 - 0.5 * progress));
    }

    public void open(String text, Runnable onAccept) {
        val clientApi = Enginex.getClientApi();
        text = clientApi.languageManager().getCurrentLocale().formatMessage(text);
        text = String.join("\n", clientApi.fontRenderer().listFormattedStringToWidth(text, 150));
        System.out.println(text);
        textElement.setValue(text);

        confirmButton.setSize(new V3(textElement.getSize().getX() / 2 - 5, 38));
        cancelButton.setSize(new V3(textElement.getSize().getX() / 2 - 5, 38));
        backgroundElement.setSizeX(8 + textElement.getSize().getX() + 10 + 8)
                .setSizeY(8 + textElement.getSize().getY() + 14 + confirmButton.getSize().getY() + 8);

        this.onAccept = onAccept;
        super.open();
    }

}
