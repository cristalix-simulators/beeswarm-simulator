package dev.matswuuu.beeswarm.mod.settings.option;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.selector.Toggle;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public abstract class SettingsOption {

    String name;

    abstract public AbstractElement<?> getElement();

    abstract public JsonElement getValue();

    abstract public void setValue(JsonElement value);

}
