package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.screen.quest.Quest;
import dev.matswuuu.beeswarm.screen.quest.QuestElement;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class QuestReader implements ByteBufReader<Quest> {

    @Override
    public Class<?> getType() {
        return Quest.class;
    }

    @Override
    public Quest read(ByteBufReadContext context, AdvancedByteBuf source) {
        val name = source.readString();
        val localizedName = source.readString();

        val quest = new Quest(localizedName);

        while (source.isReadable()) {
            val requirement = source.readString();
            val key = source.readString();
            val required = source.readDouble();

            quest.addElement(key, new QuestElement(required, requirement));
        }
        return null;
    }

}
