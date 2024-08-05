package dev.matswuuu.beeswarm.screen.donate;

import dev.matswuuu.beeswarm.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateScreen extends GuiScreen {

    int key = Keyboard.KEY_I;
    ConfirmationModal confirmationModal = new ConfirmationModal();
    List<DonateGroup> groups = new ArrayList<>();
    VerticalScrollView<VerticalLayout> scroll;
    CarvedRectangle backgroundElement;

    public DonateScreen() {
        val donateShopText = new Text("Донат-магазин")
                .setScale(1.16)
                .setPos(new V3(12, 12));
        val balanceText = new Text("9999 <эмодзи кристаллика>")
                .setScale(1.16)
                .setPos(new V3(-12, 12));

        scroll = new VerticalScrollView<VerticalLayout>()
                .setSize(new V3(760, 754));
        scroll.getHandle()
                .setColor(Palette.GREY.alpha(0.62));
        scroll.getBar()
                .setColor(Palette.GREY_DARK.alpha(0.62));

        backgroundElement = new CarvedRectangle()
                .setSize(new V3(802, 808))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .addChild(donateShopText, balanceText);

        addModal(confirmationModal);
        addChild(backgroundElement);
    }

    public void addGroup(DonateGroup group) {
        groups.add(group);
        scroll.addChild(group);
    }

    @Override
    public void open() {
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
    public void keyTyped(Screen screen, char c, int code) {
        if (code == key) close();
        else super.keyTyped(screen, c, code);
    }


}
