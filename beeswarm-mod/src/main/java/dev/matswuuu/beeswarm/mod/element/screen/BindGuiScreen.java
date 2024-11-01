package dev.matswuuu.beeswarm.mod.element.screen;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.GuiScreen;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
@AllArgsConstructor
public class BindGuiScreen<T extends AbstractElement<T>> extends AnimatedGuiScreen<T> {

    int key;

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == key) close();
        else super.keyTyped(screen, c, code);
    }

}
