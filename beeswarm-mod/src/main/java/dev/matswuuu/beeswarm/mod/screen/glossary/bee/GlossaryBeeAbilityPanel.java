package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.utils.Palette2;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class GlossaryBeeAbilityPanel extends Mask {

    public static final String COMPONENT_ID = "glossary-bee-ability-panel";

    public void addElement(Element element) {
        val layout = getElementById("abilities-layout");
        layout.addChild(element);
        setSizeY(32 + 14 + layout.getSize().getY() + 14);
    }

    @Override
    public Mask clone() {
        return copy(new GlossaryBeeAbilityPanel());
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public static class Element extends Mask {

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
