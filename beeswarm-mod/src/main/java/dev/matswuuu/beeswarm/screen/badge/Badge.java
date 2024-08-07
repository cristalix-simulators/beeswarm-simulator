package dev.matswuuu.beeswarm.screen.badge;

import dev.matswuuu.beeswarm.screen.quest.Quest;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.List;

@Builder
@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge extends Mask {

    private static final Color BROWN = new Color("#4F44429E");

    String imagePath;
    String name;
    String localizedName;
    String buff;

    @NonFinal
    int buffPercent;
    @NonFinal
    long completed;
    @NonFinal
    double required;
    @NonFinal
    String rank;

    public Badge(String imagePath,
                 String name,
                 String localizedName,
                 String buff,
                 int buffPercent,
                 long completed,
                 double required,
                 String rank
    ) {
        this.imagePath = imagePath;
        this.name = name;
        this.localizedName = localizedName;
        this.buff = buff;
        this.buffPercent = buffPercent;
        this.completed = completed;
        this.required = required;
        this.rank = rank;

        val image = new Image(imagePath)
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER);
        val imageCarved = new Mask()
                .setSize(new V3(48, 48))
                .setPos(new V3(14, 14))
                .setOutlineColor(BROWN.alpha(0.62))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(image);

        val nameText = new Text(name)
                .setAutoSkip(220)
                .setScale(1.24)
                .setPos(new V3(76, 14))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val rewardText = new Text(I18n.of("beeswarm.badge.reward", buff, buffPercent))
                .setAutoSkip(374)
                .setPos(new V3(14, -54))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        val completedText = new Text(Utils.formatNumber(completed) + "/" + Utils.formatNumber(required))
                .setPos(new V3(0, 24))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        val rankText = new Text(rank)
                .setPos(new V3(0, 24))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val progressBar = new ProgressBar(0.23)
                .setInset(0)
                .setCarveSize(2)
                .setSize(new V3(362, 6))
                .setPos(new V3(0, -36))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(completedText, rankText);
        progressBar.getBar()
                .setSizeY(8)
                .setColor(Palette.GREEN);

        setOutline(2);
        setOutlineColor(BROWN.alpha(0.62));
        setSize(new V3(384, 24 + 54 +
                imageCarved.getSize().getY() +
                progressBar.getSize().getY() +
                rewardText.getSize().getY() +
                completedText.getSize().getY())
        );
        addChild(imageCarved, nameText, rewardText, progressBar);
    }

}
