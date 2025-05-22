package dev.matswuuu.beeswarm.mod.screen.quest.listener;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.screen.quest.QuestElement;
import dev.matswuuu.beeswarm.mod.screen.quest.QuestManager;
import dev.matswuuu.beeswarm.mod.screen.quest.QuestRequirementElement;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class QuestScreenLoadEventListener implements MessageListener<AdvancedByteBuf> {

    QuestManager questManager;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.QUEST_SCREEN_OPEN;
    }

    @Override
    public void onMessageReceived(AdvancedByteBuf object) {
        val quests = object.readCollection(new ArrayList<>(), data -> {
            val questKey = data.readString();
            val requirements = data.readCollection(new ArrayList<>(), data2 -> {
                val requirement = QuestRequirement.values()[data2.readInt()];
                val key = data2.readString();
                val value = data2.readLong();
                val completed = data2.readDouble();

                val element = new QuestRequirementElement(requirement, key, value);
                element.setCompleted(completed);
                return element;
            });

            return new QuestElement(questKey, requirements);
        });


    }

}
