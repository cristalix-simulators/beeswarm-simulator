package dev.matswuuu.beeswarm.screen.slot;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.element.AbstractTooltip;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

public class GiftedBonusTooltip extends AbstractTooltip {

    public GiftedBonusTooltip(List<String> giftedBonus) {
        val giftedBonusText = new Text(I18N.BEESWARM_BEE_HIVE_BOLD_GIFTED_BONUS)
                .setScale(1.24)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val giftedBonusCarved = new CarvedRectangle()
                .setColor(Palette.GREY_MIDDLE)
                .setOriginAndAlign(Relative.TOP)
                .addChild(giftedBonusText);

        val giftedBonusLayout = new VerticalLayout(8)
                .setPos(new V3(14, 58));
        for (var s : giftedBonus) {
            val text = new Text(s).setScale(1.16);
            giftedBonusLayout.addChild(text);
        }

        panel.setShadowSize(36)
                .setColor(Palette.GREY_DARK)
                .setEnabled(false)
                .addChild(giftedBonusCarved, giftedBonusLayout);
        PostOverlay.add(panel);

        var x = (giftedBonusText.getSize().getX() + 14) * 1.24;
        x = Math.max((giftedBonusLayout.getSize().getX() + 14) * 1.16, x);
        x += 14;
        giftedBonusCarved.setSize(new V3(x, 48));
        panel.setSize(new V3(x, giftedBonusCarved.getSize().getY() + 10 +
                giftedBonusLayout.getSize().getY() + 18));
    }

}