package dev.matswuuu.beeswarm.mod.screen.badge;

import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.beeswarm.mod.utils.Utils;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge extends Mask {

    Text buffText;
    Text completionText;
    Text rankText;
    ProgressBar progressBar;

    String localizedName;
    String buff;

    @NonFinal
    long completed;
    @NonFinal
    double required;

    public Badge(String imagePath, String localizedName, String buff) {
        this.localizedName = localizedName;
        this.buff = buff;

        val image = new Image(imagePath)
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER);
        val imageMask = new Mask()
                .setSize(new V3(48, 48))
                .setPos(new V3(14, 14))
                .setOutlineColor(Palette2.BROWN_LIGHT.alpha(0.62))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(image);

        val nameText = new Text(localizedName)
                .setAutoSkip(180)
                .setScale(1.24)
                .setPos(new V3(76, 14))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.TOP_LEFT);
        buffText = new Text()
                .setAutoSkip(374)
                .setPos(new V3(14, -54))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        completionText = new Text()
                .setPos(new V3(0, 24))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        rankText = new Text()
                .setPos(new V3(0, 24))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        progressBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(362, 6))
                .setPos(new V3(0, -36))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(completionText, rankText);
        progressBar.getBar()
                .setSizeY(8)
                .setColor(Palette.GREEN);

        setOutline(2);
        setOutlineColor(Palette2.BROWN_LIGHT.alpha(0.62));
        setSize(new V3(384, 24 + 54 +
                imageMask.getSize().getY() +
                progressBar.getSize().getY() +
                buffText.getSize().getY() +
                completionText.getSize().getY())
        );
        addChild(imageMask, nameText, buffText, progressBar);
    }

    public Badge setBuffPercent(int buffPercent) {
        buffText.setValue(I18n.of("beeswarm.badge.reward", buff, buffPercent));
        return this;
    }

    private void update() {
        completionText.setEnabled(required > 0)
                .setValue(Utils.formatNumber(completed) + "/" + Utils.formatNumber(required));
        progressBar.setProgress(required > 0 ? completed / required : 1);
    }

    public Badge setCompleted(long completed) {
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

}
