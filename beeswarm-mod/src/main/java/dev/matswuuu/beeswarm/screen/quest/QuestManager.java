package dev.matswuuu.beeswarm.screen.quest;

import dev.matswuuu.beeswarm.hud.bind.BindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBindElement;
import dev.matswuuu.beeswarm.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestManager implements Manager, HotBarBind {

    Map<String, Quest> quests = new HashMap<>();
    GridLayout container = new GridLayout(LayoutPriority.HORIZONTAL, 0, 2, 20)
            .setSize(new V3(840, 420));
    QuestScreen screen = new QuestScreen(container);

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
//        modTransferManager.registerChannel("bss:add_quest", this::addQuest);
//        modTransferManager.registerChannel("bss:update_quests", this::updateQuests);
//        modTransferManager.registerChannel("bss:remove_quest", this::removeQuest);
    }
//
//    private void addQuest(AdvancedModTransfer data) {
//        container.removeChild(quests.get(name));
//        container.addChild(quest);
//        val children = container.getChilds();
//        for (val q : children) {
//            val index = children.indexOf(q);
//            val size = q.getSize();
//
//            double previous = 0;
//            if (index - 2 > -1) {
//                val c = children.get(index - 2);
//                previous = c.getSize().getY() + c.getOffset().getY();
//            }
//
//            val x = index % 2 == 0 ? 0 : size.getX() + 20;
//            val y = index > 1 ? (previous + 20) : 0;
//            q.setOffset(new V3(x, y));
//        }
//
//        quests.put(name, quest);
//    }
//
//    private void updateQuests(AdvancedModTransfer data) {
//        while (data.isReadable()) {
//            val name = data.readString();
//            val size = data.readInt();
//
//            val completed = new HashMap<String, Double>();
//            for (int i = 0; i < size; i++)
//                completed.put(data.readString(), data.readDouble());
//
//            val quest = quests.get(name);
//            if (quest != null) quest.update(completed);
//        }
//
//        screen.open();
//    }
//
//    private void removeQuest(AdvancedModTransfer data) {
//        val name = data.readString();
//
//        val quest = quests.remove(name);
//        container.removeChild(quest);
//    }

    @Override
    public BindElement getElement() {
        return new HotBarBindElement(2, "2", "quests");
    }

    @Override
    public int getKey() {
        return screen.getKey();
    }

    @Override
    public void onPress() {
        CommandUtils.sendCommand("quests");
    }

}
