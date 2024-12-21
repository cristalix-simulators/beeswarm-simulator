package dev.matswuuu.beeswarm.mod.bytebuf.readers.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.SproutTextInfo;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.val;

public class SproutReader implements ByteBufReader<SproutTextInfo> {

    @Override
    public Class<?> getType() {
        return SproutTextInfo.class;
    }

    @Override
    public SproutTextInfo read(ByteBufReadContext context, AdvancedByteBuf source) {
        val information = CollectionUtils.listOf(
                I18N.BEESWARM_FIELD_SPROUT_INFO_DAMAGE,
                I18N.BEESWARM_FIELD_SPROUT_INFO_TOTAL_DAMAGE,
                I18N.BEESWARM_FIELD_SPROUT_INFO_HEALTH,
                I18N.BEESWARM_FIELD_SPROUT_INFO_TIME_LEFT
        );

        val sprout = SproutTextInfo.builder()
                .field(source.readString())
                .worldTextId(source.readUUID())
                .title(source.readString())
                .health(source.readInt())
                .timeRemove(source.readLong())
                .information(information)
                .build();

        sprout.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_DAMAGE, "?", "?");
        sprout.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_TOTAL_DAMAGE, "?");
        sprout.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_HEALTH,
                NumberFormatter.formatNumber(sprout.getHealth()));
        sprout.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_TIME_LEFT, "?");

        return sprout;
    }

}
