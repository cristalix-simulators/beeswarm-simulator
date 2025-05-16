package dev.matswuuu.beeswarm.mod.screen.settings;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.mod.screen.settings.option.ListSettingsOption;
import dev.matswuuu.beeswarm.mod.screen.settings.option.SettingsOption;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.SwitcherUpdateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.List;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.selector.Switcher;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.Rectangle;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SettingsScreen extends BindGuiScreen<CarvedRectangle> {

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

        val settingsText = new Text("beeswarm.mod-settings.label")
                .setPos(new V3(0, -28));
        val switcher = new Switcher(
                "beeswarm.mod-settings.category.particles",
                "beeswarm.mod-settings.category.animations",
                "beeswarm.mod-settings.category.other"
        );
        switcher.setSize(new V3(480, 38))
                .setColor(Palette.GREY_DARK_62);
        switcher.registerEvent(SwitcherUpdateEvent.class, event -> switchOptions(event.getIndex()));
        for (var i = 0; i < switcher.getNames().length; i++) {
            switcher.getElement(i).setSizeX(160);
        }

        textsLayout = new VerticalLayout()
                .setPos(new V3(14, 50))
                .setSpacing(24);

        controllersLayout = new VerticalLayout()
                .setPos(new V3(-14, 50))
                .setSpacing(14)
                .setOriginAndAlign(Relative.TOP_RIGHT);

        rootElement = new CarvedRectangle()
                .setSize(new V3(480, 350))
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(settingsText, switcher, textsLayout, controllersLayout);

        addChild(rootElement);
        switchOptions(0);
    }

    private void switchOptions(int categoryIndex) {
        textsLayout.clearChildren();
        controllersLayout.clearChildren();

        for (val option : options.get(categoryIndex)) {
            textsLayout.addChild(option.getTextElement());
            controllersLayout.addChild(option.getOptionElement());
        }
    }

}
