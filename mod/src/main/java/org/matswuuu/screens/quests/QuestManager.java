package org.matswuuu.screens.quests;

import com.google.gson.Gson;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.screens.badges.BadgeElement;
import org.matswuuu.screens.badges.BadgeScreen;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestManager {
    Map<String, QuestElement> quests = new HashMap<>();
    Flex flex = new Flex(LayoutPriority.HORIZONTAL, 900, 10);
    QuestScreen screen = new QuestScreen(flex);

    public QuestManager() {
        ModTransfer.registerChannel("bss:add_quest", this::addQuest);
        ModTransfer.registerChannel("bss:update_quest", this::updateQuest);
        ModTransfer.registerChannel("bss:remove_quest", this::removeQuest);
        ModTransfer.registerChannel("bss:open_quest_menu", data -> screen.open());
    }

    private void addQuest(ModTransfer data) {
        val name = data.readString();
        val localizedName = data.readString();

        val requirements = new ArrayList<Requirement>();
        while (data.isReadable()) {
            val textRequirement = data.readString();
            val required = data.readDouble();
            val completed = data.readDouble();

            val requirement = new Requirement(textRequirement, required, completed);
            requirements.add(requirement);
        }

        val quest = new QuestElement(localizedName, requirements);

        flex.addChild(quest);
        quests.put(name, quest);
    }

    private void updateQuest(ModTransfer data) {
        val name = data.readString();
        val quest = quests.get(name);

        while (data.isReadable()) {
            val index = data.readInt();
            val completed = data.readDouble();

            quest.update(index, completed);
        }
    }

    private void removeQuest(ModTransfer data) {
        val name = data.readString();

        val quest = quests.remove(name);
        flex.removeChild(quest);
    }

    public void open() {
        new ModTransfer().send("bss:request_quests");
    }
}
