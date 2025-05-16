package dev.matswuuu.beeswarm.mod.screen.settings.option;

import com.google.gson.JsonPrimitive;
import lombok.val;
import gg.cristalix.enginex.element.selector.Toggle;
import gg.cristalix.enginex.event.element.ToggleUpdateEvent;

public class BooleanSettingsOption extends SettingsOption<Toggle> {

    public BooleanSettingsOption(int categoryIndex, String key) {
        super(categoryIndex, key, new Toggle());
        optionElement.registerEvent(ToggleUpdateEvent.class, event -> {
            val primitive = new JsonPrimitive(event.getStatus() == Toggle.Status.ON);
            setValue(primitive);
        });
    }

    @Override
    public void setValue(JsonPrimitive value) {
        try { // todo: use try catch to fix 'asynchronous playsound' because of Falmer
            if (!value.equals(getValue()))
                optionElement.setStatus(value.getAsBoolean());
        } catch (Exception ignore) {
        }

        super.setValue(value);
    }

}
