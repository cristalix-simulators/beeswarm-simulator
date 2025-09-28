package dev.matswuuu.beeswarm.glossary.page.bee;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.PassiveAbility;
import dev.matswuuu.beeswarm.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.util.Palette2;
import gg.cristalix.enginex.element.Text;
import lombok.val;

import java.util.Collection;

public class PassiveLayout extends CharacteristicLayout {

    public PassiveLayout() {
        super(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_PASSIVES);
    }

    public void setPassives(Collection<PassiveAbility> passives) {
        for (val passive : passives) {
            val element = new Text(String.format(I18NPattern.PASSIVE_DESCRIPTION, passive))
                    .setAutoSkip(372)
                    .setColor(Palette2.TEXT_GRAY.alpha(0.86));
            characteristicsLayout.addChild(element);
        }
    }

}
