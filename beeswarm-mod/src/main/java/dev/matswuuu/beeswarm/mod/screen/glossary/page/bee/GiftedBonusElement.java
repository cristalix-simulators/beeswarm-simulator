package dev.matswuuu.beeswarm.mod.screen.glossary.page.bee;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.utils.Palette2;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class GiftedBonusElement extends VerticalLayout implements GiftedBeeElement {

    public GiftedBonusElement() {
        val nameText = new Text(I18N.BEESWARM_BEE_HIVE_BOLD_GIFTED_BONUS)
                .setPos(new V3(14, 14));
        val nameCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setSize(new V3(372, 32))
                .setColor(Palette.YELLOW)
                .addChild(nameText);

        val buffsLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(14, 10));

        val informationMask = new Mask()
                .setSize(new V3(372, 156))
                .addChild(buffsLayout);

        setSize(new V3(372, 186));
        setColor(Palette2.BROWN_MIDDLE);
        addChild(nameCarved, informationMask);
    }

    @Override
    public void setGifted(boolean gifted) {
        setEnabled(gifted);
    }

}
