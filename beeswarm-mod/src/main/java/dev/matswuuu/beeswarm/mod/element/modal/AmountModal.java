package dev.matswuuu.beeswarm.mod.element.modal;

import dev.matswuuu.beeswarm.mod.utils.CooldownUtil;
import dev.matswuuu.beeswarm.mod.utils.Utils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.element.InputTextUpdateEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmountModal extends GuiModal {

    final Input input;
    long total;
    Consumer<Long> onAccept;

    public AmountModal() {
        input = new Input()
                .setFilter("0123456789")
                .setSize(new V3(234, 34))
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP);
        input.registerEvent(InputTextUpdateEvent.class, event -> {
            val text = event.getText();
            if (text.startsWith("0")) event.setText("1");
            try {
                if (!text.isEmpty() && Long.parseLong(text) > total)
                    event.setText(total == 0 ? "" : String.valueOf(total));
            } catch (NumberFormatException e) {
                event.setText(String.valueOf(Long.MAX_VALUE));
            }
        });

        val confirmButton = new MaterialButton("beeswarm.util.confirm", ButtonColor.GREEN)
                .setSize(new V3(200, 34))
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM);
        confirmButton.registerEvent(ButtonActionEvent.class, event -> {
            if (input.getText().isEmpty()) return;
            close();

            val cooldownId = "amount-modal";
            if (!CooldownUtil.isOnCooldown(cooldownId)) {
                CooldownUtil.setOnCooldown(cooldownId, 1, TimeUnit.SECONDS);
                onAccept.accept(Long.parseLong(input.getText()));
            }
        });

        val backgroundElement = new CarvedRectangle()
                .setSize(new V3(258, 110))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(input, confirmButton);

        addChild(backgroundElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.25, (element, progress) ->
                backgroundElement.setScale(0.5 + 0.5 * progress));
        setCloseAnimation(0.25, (element, progress) ->
                backgroundElement.setScale(1 - 0.5 * progress));
    }

    public void open(long total, Consumer<Long> onAccept) {
        this.total = total;
        this.onAccept = onAccept;

        input.setPlaceHolder(I18n.of("beeswarm.util.amountscreen", Utils.formatNumber(total)))
                .setText("");

        super.open();
    }

}
