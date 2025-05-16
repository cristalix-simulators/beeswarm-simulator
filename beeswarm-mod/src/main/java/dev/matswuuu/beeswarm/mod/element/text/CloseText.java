package dev.matswuuu.beeswarm.mod.element.text;

import dev.matswuuu.beeswarm.I18N;
import lombok.val;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;

public class CloseText extends Text {

    public CloseText(String defaultText, Runnable runnable) {
        setValue(defaultText);
        registerEvent(HoverEvent.class, event -> {
            val text = event.isHover() ?
                    I18N.BEESWARM_ELEMENT_SCREEN_REWARD_PREVIEW_CLOSE_BUTTON : defaultText;
            setValue(text);
        });
        registerEvent(MouseLeftReleaseEvent.class, event -> runnable.run());

    }

}
