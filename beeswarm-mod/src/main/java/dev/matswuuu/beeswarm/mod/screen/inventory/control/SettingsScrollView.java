package dev.matswuuu.beeswarm.mod.screen.inventory.control;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.element.ScrollViewLayoutElementHiddenEvent;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.manager.InteractionManager;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.util.function.TriConsumer;
import lombok.val;

public class SettingsScrollView extends VerticalScrollView<VerticalLayout> {

    public SettingsScrollView() {
        layout.setSpacing(14);
        handle.setColor(Palette.GREY_62);
        bar.setColor(Palette.GREY_DARK_62);

        setSize(new V3(606, 382));
        setPos(new V3(14, 14));
        setOriginAndAlign(Relative.TOP_LEFT);
        setEnabled(false);
    }
    
    private void addOption(SettingsOption option) {
        val description = String.format(I18NPattern.MOD_SETTINGS_DESCRIPTION_PATTERN, option.getName());
        val descriptionText = new Text(description)
                .setOriginAndAlign(Relative.LEFT);
        val optionElement = option.getElement();
        optionElement.setOriginAndAlign(Relative.RIGHT);

        val container = new Container()
                .setSize(new V3(606, optionElement.getSize().getY()))
                .addChild(descriptionText, optionElement);
        addChild(container);
    }

    public void update() {
        clearChildren();
        val settingsService = BeanInjector.getInstance().get(SettingsService.class);
        val options = settingsService.getOptions().values();
        for (val option : options) {
            addOption(option);
        }
    }

}
