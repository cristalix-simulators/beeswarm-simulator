package dev.matswuuu.beeswarm.mod.quest.listener;

import dev.matswuuu.beeswarm.Binds;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.input.bind.BindManager;
import dev.matswuuu.beeswarm.mod.quest.element.screen.QuestElement;
import dev.matswuuu.beeswarm.mod.quest.element.screen.QuestRequirementElement;
import dev.matswuuu.beeswarm.mod.quest.element.screen.QuestScreen;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class QuestScreenLoadEventListener implements MessageListener<AdvancedByteBuf> {

    BindManager bindManager;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.QUEST_SCREEN_OPEN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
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

        val bind = bindManager.getBind(Binds.OPEN_QUESTS);
        new QuestScreen(bind.getKey(), quests).open();
    }

}
