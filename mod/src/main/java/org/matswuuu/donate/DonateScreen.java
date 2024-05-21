package org.matswuuu.donate;

import dev.xdark.clientapi.gui.Screen;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.GuiScreen;

public class DonateScreen extends GuiScreen {

    public DonateScreen() {

    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if ((code == 1) || (code == Keyboard.KEY_E)) {
            close();
        } else {
            val focusedElement = Enginex.getHoverController().getFocusedElement();
            if (focusedElement != null) focusedElement.keyPress(code);
        }
    }

}
