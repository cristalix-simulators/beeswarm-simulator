package dev.matswuuu.beeswarm.hud.bind.element;

import dev.xdark.clientapi.settings.KeyBinding;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.Text;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class OverlayBindElement extends HorizontalLayout {

    int index;
    String description;
    KeyBinding keyBinding;
    Text keyText;

    public OverlayBindElement(int index, KeyBinding keyBinding) {
        this.index = index;
        this.description = keyBinding.getDescription();
        this.keyBinding = keyBinding;
        this.keyText = new Text().setRenderLayer(Long.MAX_VALUE);
        setKey(keyBinding.getKeyCode());
    }

    abstract public void setKey(int key);

}
