package dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.hud.bind.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Bean;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.lwjgl.input.Keyboard;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SprinklerHotBarBind implements Bean, HotBarBind {

    OverlayBindElement element =
            new HotBarBindElement(4, Keyboard.KEY_4, I18N.BEESWARM_BIND_PLACE_SPRINKLER, "sprinkler");

    @Override
    public void onPress() {
        CommandUtils.sendCommand("placesprinkler");
    }

}
