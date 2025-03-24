package dev.matswuuu.beeswarm.bytebuf.writers.screen;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.bear.BearManager;
import dev.matswuuu.beeswarm.bear.quest.data.BearQuestData;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class QuestWriter implements ByteBufWriter<BearQuestData> {

    BearManager bearManager;

    @Override
    public void write(ByteBufWriteContext context, BearQuestData source,
                      AdvancedByteBuf byteBuf) {
        var bearName = bearManager.getBearByQuest(source.getName()).getLocalizedName();
        var localizedName = I18n.of(I18N.BEESWARM_QUEST_NAME, source.getLocalizedName(), bearName);
        byteBuf.writeString(localizedName);

        var requirements = source.getRequirements();
        var completedRequirements = source.getCompletedRequirements();
        var size = requirements.values().stream()
                .mapToInt(Map::size)
                .sum();
        byteBuf.writeInt(size);

        for (var e : requirements.entrySet()) {
            for (var e2 : e.getValue().entrySet()) {
                var requirement = e.getKey();
                var key = e2.getKey();
                var value = e2.getValue();

                byteBuf.writeString(requirement + key)
                        .writeLong(value)
                        .writeString(requirement.applyTemplate(key, value));

                var completed = 0D;
                if (completedRequirements.containsKey(requirement) &&
                        completedRequirements.get(requirement).containsKey(key)) {
                    completed = completedRequirements.get(requirement).get(key);
                }

                byteBuf.writeDouble(completed);
            }
        }
    }

}
