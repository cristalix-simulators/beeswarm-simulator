package dev.matswuuu.beeswarm.bytebuf.handlers;

import dev.matswuuu.beeswarm.badge.BadgeService;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.sprukkit.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Entity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BadgeWriter implements ByteBufWriter<BadgeData> {

    BadgeService badgeService;

    @Override
    public void write(ByteBufWriteContext context, BadgeData source,
                      AdvancedByteBuf byteBuf) {
        var badge = badgeService.getBadge(source);
        byteBuf.writeString(source.getName())
                .writeString(badge.getLocalizedName())
                .writeString(badge.getBuff().getName())
                .writeLongCollection(badge.getRequirementValues())
                .writeDoubleCollection(badge.getBuffValues())
                .writeInt(source.getType().ordinal());
    }

}
