package dev.matswuuu.beeswarm.ald.settings.option;

import com.google.gson.JsonElement;
import gg.cristalix.enginex.element.AbstractElement;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public abstract class SettingsOption {

    String name;

    abstract public AbstractElement<?> getElement();

    abstract public JsonElement getValue();

    abstract public void setValue(JsonElement value);

}
