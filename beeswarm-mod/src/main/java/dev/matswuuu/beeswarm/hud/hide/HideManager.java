package dev.matswuuu.beeswarm.hud.hide;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.configuration.ConfigurationManager;
import dev.matswuuu.beeswarm.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.hud.bind.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.hud.bind.bottomright.BottomRightBindElement;
import dev.matswuuu.beeswarm.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HideManager implements Manager, BottomRightBind {

    @Getter
    BottomRightBindElement element =
            new BottomRightBindElement(0, Keyboard.KEY_H, "beeswarm.hud.hide");
    ConfigurationManager configurationManager;

    @NonFinal
    boolean hidden;

    @Override
    public void initialize() {
        val json = configurationManager.getJson();
        hidden = json.has("hidden") && json.get("hidden").getAsBoolean();
        updateDescriptionText();

        if (hidden) CommandUtils.sendCommand("hide", true);
    }

    @Override
    public void disable() {
        configurationManager.getJson().addProperty("hidden", hidden);
    }

    @Override
    public void onPress() {
        hidden = !hidden;
        CommandUtils.sendCommand("hide", hidden);
    }

    private void updateDescriptionText() {
        element.getDescriptionText().setValue(hidden ?
                I18N.BEESWARM_HUD_SHOW_PLAYERS : I18N.BEESWARM_HUD_HIDE_PLAYERS);
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        BottomRightBind.super.onKeyBindingChange(newKey);
        updateDescriptionText();
    }

}
