package dev.matswuuu.beeswarm.mod.input.bind;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.hud.bind.BottomRightBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.bind.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.bottomright.BottomRightManager;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar.HotBarManager;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;

import java.util.Arrays;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BindConfiguration implements Manager {

    BindManager bindManager;
    HotBarManager hotBarManager;
    BottomRightManager bottomRightManager;

    @Override
    public void syncInitialize() {
        val donateElement = new BottomRightBindElement(1, Keyboard.KEY_I, I18N.BEESWARM_HUD_DONATE);
        val donateBind = new BottomRightBind() {
            @Override
            public void onPress() {
                CommandUtils.sendCommand("donate");
            }

            @Override
            public OverlayBindElement getElement() {
                return donateElement;
            }
        };

        val sprinklerElement = new HotBarBindElement(4, Keyboard.KEY_4, I18N.BEESWARM_BIND_PLACE_SPRINKLER, "sprinkler");
        val sprinklerBind = new HotBarBind() {
            @Override
            public void onPress() {
                CommandUtils.sendCommand("placesprinkler");
            }

            @Override
            public OverlayBindElement getElement() {
                return sprinklerElement;
            }
        };

        bindManager.register(Arrays.asList(donateBind, sprinklerBind));
        hotBarManager.register(Arrays.asList(sprinklerBind));
        bottomRightManager.register(Arrays.asList(donateBind));
    }

}
