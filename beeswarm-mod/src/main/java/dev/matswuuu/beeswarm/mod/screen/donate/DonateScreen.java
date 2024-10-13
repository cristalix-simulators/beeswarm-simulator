package dev.matswuuu.beeswarm.mod.screen.donate;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.mod.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateScreen extends BindGuiScreen {

    ConfirmationModal confirmationModal = new ConfirmationModal();
    Text balanceText;
    VerticalScrollView<VerticalLayout> scroll;
    CarvedRectangle backgroundElement;

    public DonateScreen(int key) {
        super(key);

        val donateShopText = new Text("beeswarm.donate.screen.name")
                .setScale(1.16)
                .setPos(new V3(0, -32))
                .setOriginAndAlign(Relative.TOP_LEFT);
        balanceText = new Text()
                .setScale(1.16)
                .setPos(new V3(0, -32))
                .setOriginAndAlign(Relative.TOP_RIGHT);

        scroll = new VerticalScrollView<VerticalLayout>()
                .setSize(new V3(760, 780))
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP);
        scroll.getLayout()
                .setSpacing(18);
        scroll.getHandle()
                .setColor(Palette.GREY.alpha(0.62));
        scroll.getBar()
                .setPos(new V3(0, 0))
                .setColor(Palette.GREY_DARK.alpha(0.62));

        backgroundElement = new CarvedRectangle()
                .setSize(new V3(802, 808))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(donateShopText, balanceText, scroll);

        addModal(confirmationModal);
        addChild(backgroundElement);
    }

    public void addGroup(DonateGroup group) {
        scroll.addChild(group);

        for (val element : group.getElements()) {
            element.getBuyButton().registerEvent(ButtonActionEvent.class, event -> {
                val localizedName = I18n.of("beeswarm.donate.confirmation",
                        element.getLocalizedName(), Utils.formatNumber(element.getAmount()));
                confirmationModal.open(localizedName, () -> {
                    close();
                    ModTransferManager.get().send(ModTransferChannel.DONATE_BUY,
                            element.getName(), element.getAmount());
                });
            });
        }
    }

    public void open(int balance) {
        balanceText.setValue("\uE03A " + balance);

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

}
