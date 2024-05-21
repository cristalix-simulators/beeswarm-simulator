package org.matswuuu.invoice;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.element.VerticalScrollView;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.Collection;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceScreen extends GuiScreen {

    public static final int key = Keyboard.KEY_5;

    AbstractElement scroll = new VerticalScrollView<>()
            .setSize(new V3(810, 800))
            .setColor(Palette.GREY_MIDDLE.alpha(0.5))
            .setOriginAndAlign(Relative.CENTER);

    public InvoiceScreen(int balance, Collection<InvoiceGroup> groups) {
        Enginex.sendChatMessage(balance);
        for (val group : groups)
            scroll.addChild(group);

        addChild(scroll);
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if ((code == 1) || (code == key)) {
            close();
        } else {
            val focusedElement = Enginex.getHoverController().getFocusedElement();
            if (focusedElement != null) focusedElement.keyPress(code);
        }
    }

    @Override
    public void open() {
        super.open();

        Animation.play(scroll, "show", 0.2, (e, progress) -> {
            val scale = 0.75 + 0.25 * progress;

            e.setAlpha(progress).getScale().set(scale);
        });
    }

    @Override
    public void close() {
        val clip = Animation.play(scroll, "close", 0.15, (e, progress) -> {
            val alpha = 1 - progress;
            val scale = 1 - 0.3 * progress;

            e.setAlpha(alpha).getScale().set(scale);
        });

        clip.onComplete(element -> super.close());
    }

}
