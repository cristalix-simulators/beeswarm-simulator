package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen;

import dev.matswuuu.beeswarm.mod.screen.quest.Quest;
import dev.matswuuu.beeswarm.mod.screen.quest.QuestRequirement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

import java.util.ArrayList;

@Component
public class QuestReader implements ByteBufReader<Quest> {

    @Override
    public Class<?> getType() {
        return Quest.class;
    }

    @Override
    public Quest read(ByteBufReadContext context, AdvancedByteBuf source) {
        val localizedName = source.readString();
        val requirements = new ArrayList<QuestRequirement>();

        val size = source.readInt();
        for (int i = 0; i < size; i++) {
            val requirement = new QuestRequirement(source.readString(), source.readLong(), source.readString());
            requirement.setCompleted(source.readDouble());
            requirements.add(requirement);
        }

        return new Quest(localizedName, requirements);
    }

}
