package dev.matswuuu.beeswarm.mod.bytebuf.readers.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.i18n.I18n;

@Component
public class SproutRewardItemReader implements ByteBufReader<Sprout.SproutRewardItem> {

    @Override
    public Class<?> getType() {
        return Sprout.SproutRewardItem.class;
    }

    @Override
    public Sprout.SproutRewardItem read(ByteBufReadContext context, AdvancedByteBuf source) {
        val itemName = source.readString();
        val min = source.readInt();
        val max = source.readInt();
        val probability = source.readDouble();
        val tooltipData = TooltipData.builder()
                .cornerColor(Palette.YELLOW)
                .title(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName))
                .linesArray(
                        I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_REWARD_PREVIEW_AMOUNT_TOOLTIP_MIN, min),
                        I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_REWARD_PREVIEW_AMOUNT_TOOLTIP_MAX, max)
                )
                .build();

        return (Sprout.SproutRewardItem) new Sprout.SproutRewardItem()
                .setTexture(itemName)
                .setProbability(probability)
                .setTooltip(tooltipData);
    }

}
