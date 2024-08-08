package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class QuestWriter implements ByteBufWriter<BearQuestData> {

    FieldService fieldService;

    private String getLocalizationKey(String key) {
//        var item = itemService.getItem(key);
//        if (item != null) key = item.getLocalizedName();

        var field = fieldService.getField(key);
        if (field != null) key = field.getLocalizedName();

//        var mobLocalizedName = enemyMobManager.getMobLocalizedName(key);
//        if (mobLocalizedName != null) key = mobLocalizedName;

        return key.toLowerCase();
    }

    @Override
    public void write(ByteBufWriteContext context, BearQuestData source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getLocalizedName());
        for (var e : source.getRequirements().entrySet()) {
            for (var requirement : e.getValue().entrySet()) {
                byteBuf.write(e.getKey() + requirement.getKey())
                        .writeLong(requirement.getValue());


            }
        }
    }

}
