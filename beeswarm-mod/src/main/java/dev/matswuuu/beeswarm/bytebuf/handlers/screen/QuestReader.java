package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.screen.quest.Quest;
import dev.matswuuu.beeswarm.screen.quest.QuestRequirement;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

import java.sql.Array;
import java.util.ArrayList;

public class QuestReader implements ByteBufReader<Quest> {

    @Override
    public Class<?> getType() {
        return Quest.class;
    }

    @Override
    public Quest read(ByteBufReadContext context, AdvancedByteBuf source) {
        val localizedName = source.readString();
        val requirements = new ArrayList<QuestRequirement>();

        while (source.isReadable()) {
            val key = source.readString();
            val required = source.readLong();
            val requirement = source.readString();
            requirements.add(new QuestRequirement(key, required, requirement));
        }

        return new Quest(localizedName, requirements);
    }

}
