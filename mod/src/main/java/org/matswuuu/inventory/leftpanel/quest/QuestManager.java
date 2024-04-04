package org.matswuuu.inventory.leftpanel.quest;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestManager {
    Map<String, DropDownQuestList> questMap = new HashMap<>();

    public QuestManager() {
        ModTransfer.registerChannel("bss:add_quest", this::addQuest);
        ModTransfer.registerChannel("bss:update_quest", this::updateQuest);
    }

    private void addQuest(ModTransfer data) {
        val requirementElements = new ArrayList<DropDownQuestElement>();

        val name = data.readString();
        while (data.isReadable()) {
            val textRequirement = data.readString();
            val require = data.readInt();
            val completed = data.readInt();

            val element = new DropDownQuestElement(textRequirement, require, completed);
            requirementElements.add(element);
        }

        new DropDownQuestList(name, requirementElements);
    }

    private void updateQuest(ModTransfer data) {
        val name = data.readString();

        val quest = questMap.get(name);

//        quest.
    }
}
