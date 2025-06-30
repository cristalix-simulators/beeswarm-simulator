package dev.matswuuu.beeswarm.bytebuf.writers.screen;

import dev.matswuuu.beeswarm.badge.service.BadgeService;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Lazy)
public class BadgeWriter implements ByteBufWriter<BadgeData> {

    BadgeService badgeService;
    StatService statService;

    @Override
    public void write(ByteBufWriteContext context, BadgeData source,
                      AdvancedByteBuf byteBuf) {
        var badge = badgeService.getBadge(source);
        byteBuf.writeString(badge.name())
                .writeString(badge.imagePath())
                .writeString(statService.getLocalizedName(badge.buff()));
    }

}
