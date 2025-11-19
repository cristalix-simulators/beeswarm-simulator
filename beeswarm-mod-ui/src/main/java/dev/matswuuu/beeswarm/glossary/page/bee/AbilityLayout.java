package dev.matswuuu.beeswarm.glossary.page.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.entity.bee.BeeAbilityData;
import dev.matswuuu.beeswarm.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.util.Palette2;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Comparator;
import java.util.List;

public class AbilityLayout extends CharacteristicLayout {

    public AbilityLayout(String title) {
        super(title);
    }

    public void setAbilities(List<BeeAbilityData> abilities) {
        abilities.sort(Comparator.comparing(BeeAbilityData::isGifted));
        for (val ability : abilities) {
            val element = new Element(
                    ability.getName(),
                    ability.getDescription(),
                    ability.isGifted()
            );
            characteristicsLayout.addChild(element);
        }
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    private static class Element extends Mask {

        Container container;
        Image image;
        Text text;

        public Element(String name, String description, boolean gifted) {
            image = new Image()
                    .setSize(new V3(36, 36))
                    .setOriginAndAlign(Relative.CENTER);
            ImageUtil.setTexture(image, name);
            container = new Container()
                    .setSize(new V3(48, 48))
                    .addChild(image);
            text = new Text(String.format(I18NPattern.BEE_ABILITY_LOCALIZED_NAME_PATTERN, name))
                    .setColor(Palette2.TEXT_GRAY)
                    .setPos(new V3(62, 14));

            if (gifted) {
                setOutlineColor(Palette.YELLOW);
            }

            val tooltip = TooltipData.builder()
                    .linesArray(description)
                    .autoSkip(300)
                    .build();
            setTooltip(tooltip);
            setSize(new V3(344, 48));
            addChild(container, text);
        }

    }

}
