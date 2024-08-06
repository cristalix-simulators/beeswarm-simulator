package dev.matswuuu.beeswarm.settings;

import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HideManager implements Manager {

//    BottomRightBindElement element = new BottomRightBindElement(0, "beeswarm.hud.hideplayers", "H");

    @NonFinal
    boolean hidden;

//    @Override
//    public OverlayBindElement getElement() {
//        return element;
//    }
//
//    @Override
//    public int getKey() {
//        return Keyboard.KEY_H;
//    }
//
//    @Override
//    public void onPress() {
//        val text = element.getElementById("description", Text.class);
//        hidden = !hidden;
//        text.setValue(hidden ? "beeswarm.hud.showplayers" : "beeswarm.hud.hideplayers");
//
//        CommandUtils.sendCommand("hide");
//    }

}
