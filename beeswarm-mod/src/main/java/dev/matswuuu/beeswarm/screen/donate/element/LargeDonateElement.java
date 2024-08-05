package dev.matswuuu.beeswarm.screen.donate.element;

import dev.matswuuu.beeswarm.element.modal.ConfirmationModal;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@SuperBuilder
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LargeDonateElement extends AbstractDonateElement {

    ConfirmationModal confirmationModal;
    String description;
    int price;
    List<Integer> amounts;

    public LargeDonateElement(String name,
                              boolean bought,
                              ConfirmationModal confirmationModal,
                              String description,
                              int price,
                              List<Integer> amounts)
    {
        super(name, bought);
        this.confirmationModal = confirmationModal;
        this.description = description;
        this.price = price;
        this.amounts = amounts;

        val image = new Image(name)
                .setSize(new V3(32, 32))
                .setPos(new V3(12, 12))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val descriptionText = new Text(description)
                .setAutoSkip(275)
                .setPos(new V3(58, 12))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val amountsVertical = new HorizontalLayout(8)
                .setPos(new V3(12, -12))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        for (val amount : amounts) {
            val button = new Button("x" + amount)
                    .setSize(new V3(52, 34));
            button.registerEvent(MouseLeftReleaseEvent.class, event ->
                    confirmationModal.open("вы уверены в своей покупке?", () ->
                            ModTransferManager.get().send("bss:donate-buy", name, amount)
            ));

            amountsVertical.addChild(button);
        }

        val priceButton = new Button(price + "кристаллик эмодзи")
                .setSize(new V3(88, 34))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .setActive(!bought);

        setSize(new V3(364, 120));
        setColor(Palette.GREY_DARK.alpha(0.62));
        addChild(image, descriptionText, amountsVertical, priceButton);
    }

}
