package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.badge.BadgeData;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.beeswarm.util.Palette2;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.math.Relative;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.mask.Mask;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge extends AbstractLayout<Badge> {

    Mask imageMask;
    Text buffText;
    Text completionText;
    Text rankText;
    ProgressBar progressBar;

    public Badge(BadgeData badgeData) {
        val image = new Image()
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER);
        ImageUtil.setTexture(image, badgeData.getImagePath());
        imageMask = new Mask()
                .setSize(new V3(48, 48))
                .setPos(new V3(14, 14))
                .setOutlineColor(Palette2.BROWN_MIDDLE.alpha(0.62))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(image);

        val nameText = new Text(badgeData.getLocalizedName())
                .setAutoSkip(180)
                .setScale(1.24)
                .setPos(new V3(76, 14))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val buff = badgeData.getLocalizedBuff();
        val buffPercent = (int) (badgeData.getBuffValue() * 100);
        buffText = new Text(I18n.of("beeswarm.badge.reward", buff, buffPercent))
                .setAutoSkip(374)
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        completionText = new Text();
        completionText.setAutoSkip(150)
                .setPos(new V3(14, -14))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addFormatter(NumberTextFormatter.numberFormatter(completionText));
        rankText = new Text(badgeData.getLocalizedRank())
                .setPos(new V3(-14, -14))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        progressBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(362, 10))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(buffText);
        progressBar.getBar()
                .setSizeY(12)
                .setColor(Palette.GREEN);

        setColor(Palette.WHITE_0);
        setOutline(2);
        setOutlineColor(Palette2.BROWN_MIDDLE.alpha(0.62));
        addChild(imageMask, nameText, completionText, rankText, progressBar);

        val required = badgeData.getRequired();
        val completed = badgeData.getCompleted();
        if (required > 0) {
            progressBar.setProgressInstant((double) completed / required);
            completionText.setValue(String.format("num(%s)/num(%s)", completed, required));
        } else {
            progressBar.setProgressInstant(1);
            completionText.setValue(String.format("num(%s)", completed));
        }
    }

    @Override
    protected void rescale() {
        setSize(new V3(384, 24 + 54 +
                imageMask.getSize().getY() +
                progressBar.getSize().getY() +
                buffText.getSize().getY() +
                completionText.getSize().getY())
        );

        progressBar.setPosY(-(20 + completionText.getSize().getY()));
    }

}
