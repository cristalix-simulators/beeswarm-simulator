package dev.matswuuu.beeswarm.mod.element.hud.bind;

import dev.matswuuu.beeswarm.mod.input.bind.Bind;
import dev.xdark.clientapi.settings.KeyBinding;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class OverlayBindElement extends HorizontalLayout {

    int index;
    String description;
    KeyBinding keyBinding;
    Text keyText;

    public OverlayBindElement(int index, int key, String description) {
        super(2);
        this.index = index;
        this.description = description;

        this.keyBinding = KeyBinding.Builder.builder()
                .keyCode(key)
                .category(Bind.CATEGORY)
                .description(description)
                .build();
        this.keyText = new Text().setRenderLayer(Long.MAX_VALUE);
        setKey(keyBinding.getKeyCode());
    }

    abstract public void setKey(int key);

}
