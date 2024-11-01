package dev.matswuuu.beeswarm.mod.screen.settings.option;

import com.google.gson.JsonPrimitive;
import lombok.val;
import ru.cristalix.enginex.element.DropDownList;
import ru.cristalix.enginex.event.element.DropDownListSelectEvent;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class ListSettingsOption extends SettingsOption<DropDownList> {

    public ListSettingsOption(int categoryIndex, String key, String[] stringValues) {
        super(categoryIndex, key, new DropDownList(stringValues));

        optionElement.setSize(new V3(96, 26))
                .setColor(Palette.GREY);

        optionElement.registerEvent(DropDownListSelectEvent.class, event -> {
            val stringValue = event.getDropDownElement().getName();
            setValue(new JsonPrimitive(Integer.parseInt(stringValue)));
        });

        val elements = optionElement.getDropDownElements();
        for (int i = 0; i < elements.size(); i++) {
            val stringValue = stringValues[i];
            elements.get(i).setId("value-" + stringValue);
        }
    }

    @Override
    public void setValue(JsonPrimitive value) {
        if (!value.equals(getValue())) {
            val element = optionElement.getElementById(
                    "value-" + value.getAsInt(), DropDownList.DropDownElement.class);
            optionElement.setSelected(element);
        }

        super.setValue(value);
    }

}
