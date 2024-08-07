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
        var type = badge.getType();

        byteBuf.writeString(badge.getImagePath())
                .writeString(source.getName())
                .writeString(badge.getLocalizedName())
                .writeString(badge.getBuff().getName())
                .writeInt((int) (getValue(badge.getRequirementValues(), type) * 100))
                .writeLong(source.getCompleted())
                .writeDouble(getValue(badge.getRequirementValues(), type))
                .writeString(type.getRank());
    }

    private double getValue(List<Double> values, BadgeType type) {
        return type == BadgeType.GRANDMASTER ? -1 : values.get(type.ordinal() + 1);
    }

}
