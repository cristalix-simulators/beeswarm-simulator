package dev.matswuuu.beeswarm.mod.element.carved.button;

import dev.matswuuu.beeswarm.mod.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.GuiModal;
import ru.cristalix.enginex.element.MaterialButton;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.json.annotation.EnginexJsonVar;
import ru.cristalix.enginex.test.mod.DebugScreen;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateButton extends MaterialButton {

    public static final ConfirmationModal confirmationModal = new ConfirmationModal();
    public static double discount;

    public DonateButton() {
        registerEvents();
    }

    private void registerEvents() {
        registerEvent(ButtonLeftActionEvent.class, event -> {
            if (confirmationModal.isActive()) return;

            val modal = new GuiModal();
            modal.addChild(new CarvedRectangle().setOriginAndAlign(Relative.CENTER).setSize(new V3(123, 123)));
            modal.setCloseOnEsc(true);
            val screen = Enginex.getCurrentScreen();
//            if (!screen.getModalList().contains(confirmationModal)) {
//                screen.addModal(confirmationModal);
                screen.addModal(modal);
//            }
            modal.open();
            confirmationModal.open("are u sure", () -> {

            });
        });
    }

    @Override
    public DonateButton setText(String text) {
        textElement.setValue(text);
        setSize(new V3(32 + textElement.getSize().getX(), 38));
        return this;
    }

    public DonateButton setPrice(int price) {
        if (discount <= 0) {
            setText(price + " \uE03B");
        } else {
            val finalPrice = price - price * discount / 100;
            val text = String.format("§7§m%s§r %s\uE03B", price, finalPrice);
            setText(text);
        }

        return this;
    }

}
