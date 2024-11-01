package dev.matswuuu.beeswarm.mod.screen.settings;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.mod.screen.settings.option.ListSettingsOption;
import dev.matswuuu.beeswarm.mod.screen.settings.option.SettingsOption;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.SwitcherUpdateEvent;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SettingsScreen extends BindGuiScreen<CarvedRectangle> {

    public static final String BACKGROUND_ELEMENT_PATH = "/ui/settings/settings.json";

    Multimap<Integer, SettingsOption<?>> options = LinkedHashMultimap.create();
    AbstractLayout<?> textsLayout;
    AbstractLayout<?> controllersLayout;

    public SettingsScreen(int key, List<SettingsOption<?>> options) {
        super(key);

        for (val o : options) {
            // todo: fix when screen is closed but list is opened
            if (o instanceof ListSettingsOption)
                ((DropDownList) o.getOptionElement()).collapse();

            this.options.put(o.getCategoryIndex(), o);
        }

        mainElement = Enginex.getJsonSerializer().fromJson(BACKGROUND_ELEMENT_PATH);
        textsLayout = mainElement.getElementById("texts-layout");
        controllersLayout = mainElement.getElementById("controllers-layout");

        val switcher = mainElement.getElementById("switcher", Switcher.class);

        switcher.registerEvent(SwitcherUpdateEvent.class, event -> switchOptions(event.getIndex()));

        // todo: fix problem with category size
        for (int i = 0; i < switcher.getNames().length; i++)
            switcher.getElement(i).setSizeX(160);
        // todo: fix switcher size problem
        switcher.setSelected(0);

        addChild(mainElement);
    }

    private void switchOptions(int categoryIndex) {
        textsLayout.clearChilds();
        controllersLayout.clearChilds();

        for (val option : options.get(categoryIndex)) {
            textsLayout.addChild(option.getTextElement());
            controllersLayout.addChild(option.getOptionElement());
        }
    }

}
