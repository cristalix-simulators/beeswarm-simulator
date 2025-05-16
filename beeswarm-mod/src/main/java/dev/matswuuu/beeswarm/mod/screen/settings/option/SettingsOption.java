package dev.matswuuu.beeswarm.mod.screen.settings.option;

import com.google.gson.JsonPrimitive;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class SettingsOption<T extends AbstractElement<T>> {

    int categoryIndex;
    String key;

    Text textElement;
    T optionElement;

    @NonFinal
    private JsonPrimitive value;

    protected SettingsOption(int categoryIndex, String key, T optionElement) {
        this.categoryIndex = categoryIndex;
        this.key = key;

        val description = String.format(I18NPattern.MOD_SETTINGS_DESCRIPTION_PATTERN, key);
        this.textElement = new Text(description)
                .setAutoSkip(350);
        this.optionElement = optionElement.setPosY(1); // todo: almost fixes render
    }

    public void setValue(JsonPrimitive value) {
        this.value = value;
        new SettingsOptionValueChangedEvent<>(this).call();
    }

}
