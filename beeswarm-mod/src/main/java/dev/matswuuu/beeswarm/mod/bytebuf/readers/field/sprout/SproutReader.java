package dev.matswuuu.beeswarm.mod.bytebuf.readers.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.hud.TextInfo;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class SproutReader implements ByteBufReader<Sprout> {

    @Override
    public Class<?> getType() {
        return Sprout.class;
    }

    @Override
    public Sprout read(ByteBufReadContext context, AdvancedByteBuf source) {
        val field = source.readString();
        val id = source.readUUID();
        val title = source.readString();
        val health = source.readInt();
        val timeRemove = source.readLong();

        val textInfo = new TextInfo()
                .setTitle(title)
                .addText(I18N.BEESWARM_FIELD_SPROUT_INFO_DAMAGE)
                .addText(I18N.BEESWARM_FIELD_SPROUT_INFO_TOTAL_DAMAGE)
                .addText(I18N.BEESWARM_FIELD_SPROUT_INFO_HEALTH)
                .addText(I18N.BEESWARM_FIELD_SPROUT_INFO_TIME_LEFT);
        textInfo.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_DAMAGE, "?", "?");
        textInfo.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_TOTAL_DAMAGE, "?");
        textInfo.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_HEALTH, "?");
        textInfo.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_TIME_LEFT, "?");

        return Sprout.builder()
                .textInfo(textInfo)
                .field(field)
                .id(id)
                .health(health)
                .timeRemove(timeRemove)
                .build();
    }

}
