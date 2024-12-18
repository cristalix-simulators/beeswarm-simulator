package dev.matswuuu.beeswarm.mod.screen.settings.option;

import com.google.gson.JsonPrimitive;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.DropDownList;
import ru.cristalix.enginex.event.element.DropDownListSelectEvent;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.LinkedHashMap;
import java.util.Map;

public class MapSettingsOption extends SettingsOption<DropDownList> {

    public MapSettingsOption(int categoryIndex, String key, LinkedHashMap<String, String> stringValues) {
        super(categoryIndex, key,
                new DropDownList(stringValues.sequencedKeySet().toArray(new String[0])));

        optionElement.setSize(new V3(96, 26))
                .setColor(Palette.GREY);

        optionElement.registerEvent(DropDownListSelectEvent.class, event -> {
            val stringValue = event.getDropDownElement().getName();
            setValue(new JsonPrimitive(Integer.parseInt(stringValue)));
        });

        val elements = optionElement.getDropDownElements();
        val values = stringValues.sequencedValues().toArray();
        for (int i = 0; i < elements.size(); i++)
            elements.get(i).setId("value-" + values[i]);
    }

    @Override
    public void setValue(JsonPrimitive value) {
        if (!value.equals(getValue())) {
            val element = optionElement.getElementById(
                    "value-" + value.getAsString(), DropDownList.DropDownElement.class);
            optionElement.setSelected(element);
        }

        super.setValue(value);
    }

}
