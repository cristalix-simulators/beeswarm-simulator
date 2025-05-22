package dev.matswuuu.beeswarm.bytebuf.writers.screen;

import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
public class QuestWriter implements ByteBufWriter<QuestData> {

    @Override
    public void write(ByteBufWriteContext context, QuestData source,
                      AdvancedByteBuf byteBuf) {
        var questKey = source.getName();
        byteBuf.writeString(questKey);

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

                byteBuf.writeInt(requirement.)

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
