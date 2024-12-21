package dev.matswuuu.beeswarm.bytebuf.writers.screen;

import dev.matswuuu.beeswarm.badge.BadgeManager;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Lazy)
public class BadgeWriter implements ByteBufWriter<BadgeData> {

    BadgeManager badgeManager;
    StatService statService;

    @Override
    public void write(ByteBufWriteContext context, BadgeData source,
                      AdvancedByteBuf byteBuf) {
        var badge = badgeManager.getBadge(source);
        byteBuf.writeString(badge.imagePath())
                .writeString(badge.localizedName())
                .writeString(statService.getLocalizedName(badge.buff()));
    }

}
