package dev.matswuuu.beeswarm.mod.screen.settings.option;

import com.google.gson.JsonPrimitive;
import dev.matswuuu.beeswarm.I18NPattern;
import lombok.val;
import ru.cristalix.enginex.element.Toggle;
import ru.cristalix.enginex.event.element.ToggleUpdateEvent;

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
