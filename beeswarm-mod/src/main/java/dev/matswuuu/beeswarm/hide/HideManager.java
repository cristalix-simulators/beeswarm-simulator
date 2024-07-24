package dev.matswuuu.beeswarm.hide;

import dev.matswuuu.beeswarm.hud.bind.BindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightBindElement;
import dev.matswuuu.beeswarm.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.element.Text;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HideManager implements Manager, BottomRightBind {

    BottomRightBindElement element = new BottomRightBindElement(0, "beeswarm.hud.hideplayers", "H");

    @NonFinal
    boolean hidden;

    @Override
    public BindElement getElement() {
        return element;
    }

    @Override
    public int getKey() {
        return Keyboard.KEY_H;
    }

    @Override
    public void onPress() {
        val text = element.getElementById("description", Text.class);
        hidden = !hidden;
        text.setValue(hidden ? "beeswarm.hud.showplayers" : "beeswarm.hud.hideplayers");

        CommandUtils.sendCommand("hide");
    }

}
