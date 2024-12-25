package dev.matswuuu.beeswarm.mod.bytebuf.readers.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.i18n.I18n;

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
                .cornerColor(Palette.CYAN)
                .title(I18N.BEESWARM_FIELD_SPROUT_REWARD_PREVIEW_SCREEN_AMOUNT_TOOLTIP_TITLE)
                .linesArray(
                        I18n.of(I18N.BEESWARM_FIELD_SPROUT_REWARD_PREVIEW_SCREEN_AMOUNT_TOOLTIP_MIN, min),
                        I18n.of(I18N.BEESWARM_FIELD_SPROUT_REWARD_PREVIEW_SCREEN_AMOUNT_TOOLTIP_MIN, max)
                )
                .build();

        return (Sprout.SproutRewardItem) new Sprout.SproutRewardItem()
                .setTexture(itemName)
                .setPercent(probability)
                .setTooltip(tooltipData);
    }

}
