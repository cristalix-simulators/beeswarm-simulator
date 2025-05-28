package dev.matswuuu.beeswarm.mod.settings.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.selector.Toggle;
import gg.cristalix.enginex.event.element.ToggleUpdateEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ToggleSettingsOption extends SettingsOption {

    Toggle toggle;

    public ToggleSettingsOption(String name, Toggle.Status defaultStatus) {
        super(name);
        this.toggle = new Toggle(defaultStatus);

        toggle.registerEvent(ToggleUpdateEvent.class, event ->
                new SettingsOptionValueChangedEvent<>(this).call()
        );
    }

    @Override
    public AbstractElement<?> getElement() {
        return toggle;
    }

    @Override
    public JsonElement getValue() {
        val status = toggle.getBooleanStatus();
        return new JsonPrimitive(status);
    }

    @Override
    public void setValue(JsonElement value) {
        var status = toggle.getStatus(); // Default status
        if (value.getAsJsonPrimitive().isBoolean()) {
            status = Toggle.Status.fromBoolean(value.getAsBoolean());
        } else if (value.getAsJsonPrimitive().isString()) {
            status = Toggle.Status.valueOf(value.getAsString());
        }

        toggle.setStatusInstant(status);
    }

}
