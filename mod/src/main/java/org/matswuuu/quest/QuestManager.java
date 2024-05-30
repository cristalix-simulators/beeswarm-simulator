package org.matswuuu.quest;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestManager implements InitializableManager {

    Map<String, Quest> quests = new HashMap<>();
    AbstractElement flex = new Flex(LayoutPriority.HORIZONTAL, 900, 20).setSize(new V3(840, 450));
    QuestScreen screen = new QuestScreen(flex);

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:add_quest", this::addQuest);
        AdvancedModTransfer.registerChannel("bss:update_quests", this::updateQuests);
        AdvancedModTransfer.registerChannel("bss:remove_quest", this::removeQuest);
    }

    private void addQuest(AdvancedModTransfer data) {
        val name = data.readString();
        val localizedName = data.readString();

        flex.removeChild(quests.get(name));

        val quest = new Quest(localizedName);

        while (data.isReadable()) {
            val requirement = data.readString();
            val key = data.readString();
            val required = data.readDouble();

            quest.addElement(key, new QuestElement(required, requirement));
        }

        flex.addChild(quest);
        quests.put(name, quest);
    }

    private void updateQuests(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val size = data.readInt();

            val completed = new HashMap<String, Double>();
            for (int i = 0; i < size; i++)
                completed.put(data.readString(), data.readDouble());

            val quest = quests.get(name);
            if (quest != null) quest.update(completed);
        }

        screen.open();
    }

    private void removeQuest(AdvancedModTransfer data) {
        val name = data.readString();

        val quest = quests.remove(name);
        flex.removeChild(quest);
    }

    public void open() {
        Utils.sendCommand("quests");
    }

}
