package dev.matswuuu.beeswarm.mod.screen.badge;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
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
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.Image;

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

    String name;
    String buff;

    @NonFinal
    double completed;
    @NonFinal
    double required;

    public Badge(String name, String imagePath,  String buff) {
        this.name = name;
        this.buff = buff;

        val image = new Image(imagePath)
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER);
        imageMask = new Mask()
                .setSize(new V3(48, 48))
                .setPos(new V3(14, 14))
                .setOutlineColor(Palette2.BROWN_MIDDLE.alpha(0.62))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(image);

        val nameText = new Text(String.format(I18NPattern.BADGE_LOCALIZED_NAME_PATTERN, name))
                .setAutoSkip(180)
                .setScale(1.24)
                .setPos(new V3(76, 14))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.TOP_LEFT);
        buffText = new Text()
                .setAutoSkip(374)
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        completionText = new Text();
        completionText.setAutoSkip(150)
                .setPos(new V3(14, -14))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addFormatter(NumberTextFormatter.numberFormatter(completionText));
        rankText = new Text()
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
    }

    public Badge setBuffPercent(int buffPercent) {
        buffText.setValue(I18n.of("beeswarm.badge.reward", buff, buffPercent));
        return this;
    }

    private void update() {
        if (required > 0) {
            progressBar.setProgressInstant(completed / required);
            completionText.setValue(String.format("num(%s)/num(%s)", completed, required));
        } else {
            progressBar.setProgressInstant(1);
            completionText.setValue(String.format("num(%s)", completed));
        }
    }

    public Badge setCompleted(double completed) {
        this.completed = completed;
        update();
        return this;
    }

    public Badge setRequired(double required) {
        this.required = required;
        update();
        return this;
    }

    public Badge setRank(String rank) {
        rankText.setValue(rank);
        return this;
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

    public String getLocalizedName() {
        return String.format(I18NPattern.BADGE_LOCALIZED_NAME_PATTERN, name);
    }

}
