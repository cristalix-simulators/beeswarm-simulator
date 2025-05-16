package dev.matswuuu.beeswarm.mod.glossary.page.bee.element;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.mod.glossary.page.bee.BeeData;
import dev.matswuuu.beeswarm.mod.utils.Palette2;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;

public class AbilityLayout extends CharacteristicLayout {

    public AbilityLayout(String title) {
        super(title);
    }

    public void setAbilities(Collection<BeeData.BeeAbilityData> abilities) {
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
            image = new Image(name)
                    .setSize(new V3(36, 36))
                    .setOriginAndAlign(Relative.CENTER);
            container = new Container()
                    .setSize(new V3(48, 48))
                    .addChild(image);
            text = new Text(String.format(I18NPattern.BEE_ABILITY_LOCALIZED_NAME_PATTERN, name))
                    .setColor(Palette2.TEXT_GRAY)
                    .setPos(new V3(62, 14));

            val tooltip = TooltipData.builder()
                    .linesArray(description)
                    .autoSkip(530)
                    .build();
            setTooltip(tooltip);
            setSize(new V3(344, 48));
            addChild(container, text);
        }

    }

}
