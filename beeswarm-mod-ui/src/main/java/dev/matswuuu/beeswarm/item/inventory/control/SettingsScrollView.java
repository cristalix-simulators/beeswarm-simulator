package dev.matswuuu.beeswarm.item.inventory.control;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.settings.SettingsServiceImpl;
import dev.matswuuu.beeswarm.settings.option.SettingsOption;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.util.TextUtil;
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
        val name = option.getName();
        val description = String.format(I18NPattern.MOD_SETTINGS_DESCRIPTION_PATTERN, name);
        val nameText = new Text(String.format(I18NPattern.MOD_SETTINGS_NAME_PATTERN, name))
                .setOriginAndAlign(Relative.LEFT);
        val localizedDescription = TextUtil.getLocalizedText(description);
        if (!localizedDescription.isEmpty() && !localizedDescription.equals(description)) {
            val tooltip = TooltipData.builder()
                    .linesArray(description)
                    .autoSkip(300)
                    .build();
            nameText.setTooltip(tooltip);
        }
        val optionElement = option.getElement();
        optionElement.setOriginAndAlign(Relative.RIGHT);

        val container = new Container()
                .setSize(new V3(606, optionElement.getSize().getY()))
                .addChild(nameText, optionElement);
        addChild(container);
    }

    public void update() {
        clearChildren();
        val settingsService = BeanInjector.getInstance().get(SettingsServiceImpl.class);
        val options = settingsService.getOptions().values();
        for (val option : options) {
            addOption(option);
        }
    }

}
