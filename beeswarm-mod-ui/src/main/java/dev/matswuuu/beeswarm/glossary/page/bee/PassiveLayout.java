package dev.matswuuu.beeswarm.glossary.page.bee;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.bee.BeePassive;
import dev.matswuuu.beeswarm.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.util.Palette2;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.V3;
import lombok.val;

import java.util.Collection;

public class PassiveLayout extends CharacteristicLayout {

    public PassiveLayout() {
        super(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_PASSIVES);
    }

    public void setPassives(Collection<BeePassive> passives) {
        for (val passive : passives) {
            val element = new Text(String.format(I18NPattern.GLOSSARY_BEE_PASSIVE_PATTERN, passive))
                    .setAutoSkip(372)
                    .setColor(Palette2.TEXT_GRAY.alpha(0.86));
            characteristicsLayout.addChild(element);
        }
    }

}
