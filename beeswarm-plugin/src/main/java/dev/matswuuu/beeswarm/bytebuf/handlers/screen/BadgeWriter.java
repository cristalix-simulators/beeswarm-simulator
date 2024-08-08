package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.badge.BadgeManager;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BadgeWriter implements ByteBufWriter<BadgeData> {

    BadgeManager badgeManager;

    @Override
    public void write(ByteBufWriteContext context, BadgeData source,
                      AdvancedByteBuf byteBuf) {
        var badge = badgeManager.getBadge(source);
        var type = source.getType();
        var ordinal = type.ordinal() - 1;
        var required = type == BadgeType.GRANDMASTER ?
                -1 : badge.getRequirementValues().get(ordinal);

        byteBuf.writeString(badge.getImagePath())
                .writeString(badge.getLocalizedName())
                .writeString(badge.getBuff().getName())
                .writeInt((int) (badge.getBuffValues().get(ordinal) * 100))
                .writeLong(source.getCompleted())
                .writeDouble(required)
                .writeString(type.getRank());
    }

}
