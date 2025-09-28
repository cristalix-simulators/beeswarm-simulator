package dev.matswuuu.beeswarm.reward;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.payload.reward.OpenPossibleRewardMenuPayload;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.text.DecimalFormat;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PossibleRewardElement extends Container implements Comparable<PossibleRewardElement> {

    Image image;
    Text text;
    CarvedRectangle rootElement;

    @NonFinal
    Color rarityColor = Palette.GREY_DARK;

    @NonFinal
    double probability;

    public PossibleRewardElement(OpenPossibleRewardMenuPayload.PossibleReward reward) {
        image = new Image()
                .setSize(new V3(56, 56))
                .setOriginAndAlign(Relative.CENTER);
        text = new Text()
                .setOriginAndAlign(Relative.BOTTOM)
                .setPos(new V3(0, 22));
        rootElement = new CarvedRectangle()
                .setSize(new V3(72, 72))
                .setColor(Palette.GREY_DARK_62)
                .setOutline(2)
                .setOutlineGradientColor(rarityColor)
                .setOutlineGradientHeight(0.2)
                .addChild(image, text);

        setProbability(reward.getProbability());
        setTexture(reward.getTexture());

        val tooltipData = TooltipData.builder()
                .cornerColor(Palette.YELLOW)
                .title(reward.getLocalizedName())
                .linesArray(
                        I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_REWARD_PREVIEW_AMOUNT_TOOLTIP_MIN, NumberFormatter.simple(reward.getMin())),
                        I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_REWARD_PREVIEW_AMOUNT_TOOLTIP_MAX, NumberFormatter.simple(reward.getMax()))
                )
                .build();
        setTooltip(tooltipData);

        setSize(new V3(72, 94));
        addChild(rootElement);
    }

    public PossibleRewardElement setProbability(double probability) {
        this.probability = probability;

        val decimalFormat = new DecimalFormat("#.##");
        text.setValue(decimalFormat.format(probability * 100) + "%");
        return this;
    }

    public PossibleRewardElement setTexture(String texture) {
        ImageUtil.setTexture(image, texture);
        return this;
    }

    @Override
    public int compareTo(PossibleRewardElement o) {
        return Double.compare(probability, o.probability);
    }

}
