package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.IntStream;

@Component
public class QuestWriter implements ByteBufWriter<BearQuestData> {

    @Override
    public void write(ByteBufWriteContext context, BearQuestData source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getLocalizedName());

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

                var localizedName = requirement.getLocalizedName(key);
                var formatted = Utils.formatNumber(value);
                var args = localizedName.equals(QuestRequirement.EMPTY_KEY) ?
                        new Object[]{formatted} : new Object[]{formatted, localizedName};

                byteBuf.writeString(requirement + key)
                        .writeLong(value)
                        .writeString(I18n.of(requirement.getTemplate(), args));

                var completed = 0L;
                if (completedRequirements.containsKey(requirement) &&
                        completedRequirements.get(requirement).containsKey(key)) {
                    completed = completedRequirements.get(requirement).get(key);
                }

                byteBuf.writeLong(completed);
            }
        }
    }

}
