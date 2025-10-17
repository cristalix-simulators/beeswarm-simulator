package dev.matswuuu.beeswarm.glossary.page.mob;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.entity.bee.BeeAbilityData;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.item.element.ItemElement;
import dev.matswuuu.beeswarm.payload.reward.OpenPossibleRewardMenuPayload;
import dev.matswuuu.beeswarm.reward.PossibleRewardElement;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import dev.matswuuu.beeswarm.util.Palette2;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.text.DecimalFormat;
import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RewardLayout extends CharacteristicLayout {

    GridLayout rewardLayout;

    public RewardLayout(String title) {
        super(title);
        rewardLayout = new GridLayout(LayoutPriority.HORIZONTAL)
                .setColumns(5)
                .setInset(14)
                .setSpacing(8);
        addChild(rewardLayout);
        removeChild(characteristicsLayout);
    }

    public void setRewards(Collection<AbstractReward> rewards) {
        for (val reward : rewards) {
            val element = new PossibleRewardElement(reward);
            rewardLayout.addChild(element);
        }
    }

    @Setter
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public static class PossibleRewardElement extends Container implements Comparable<PossibleRewardElement> {

        Image image;
        Text text;
        CarvedRectangle rootElement;

        @NonFinal
        Color rarityColor;

        @NonFinal
        double probability;

        public PossibleRewardElement(AbstractReward reward) {
            image = new Image()
                    .setSize(new V3(56, 56))
                    .setOriginAndAlign(Relative.CENTER);
            text = new Text()
                    .setColor(Palette2.TEXT_GRAY.alpha(0.86))
                    .setOriginAndAlign(Relative.BOTTOM)
                    .setPos(new V3(0, 22));
            rootElement = new CarvedRectangle()
                    .setColor(Palette.WHITE_0)
                    .setSize(new V3(68, 68))
                    .setOutlineColor(Palette2.BROWN)
                    .setOutline(2)
                    .setOutlineGradientColor(rarityColor)
                    .setOutlineGradientHeight(0.2)
                    .addChild(image, text);

            setProbability(reward.getProbability());
            setTexture(reward.getName());

            if (reward instanceof Reward) {
                val r = (Reward) reward;
                val tooltipData = TooltipData.builder()
                        .cornerColor(Palette.YELLOW)
                        .title(reward.getLocalizedName())
                        .linesArray(
                                I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_REWARD_PREVIEW_AMOUNT_TOOLTIP_MIN, NumberFormatter.simple(r.getMin())),
                                I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_REWARD_PREVIEW_AMOUNT_TOOLTIP_MAX, NumberFormatter.simple(r.getMax()))
                        )
                        .build();
                setTooltip(tooltipData);
            } else {
                val tooltipData = TooltipData.builder()
                        .cornerColor(Palette.YELLOW)
                        .title(reward.getLocalizedName())
                        .build();
                setTooltip(tooltipData);
            }

            setSize(new V3(68, 90));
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

}
