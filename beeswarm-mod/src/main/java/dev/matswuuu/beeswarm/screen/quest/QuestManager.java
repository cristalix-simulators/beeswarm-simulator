package dev.matswuuu.beeswarm.screen.quest;

import dev.matswuuu.beeswarm.hud.bind.overlay.OverlayBindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBindElement;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestManager implements Manager, HotBarBind {

    @Getter
    OverlayBindElement element =
            new HotBarBindElement(2, Keyboard.KEY_2, "beeswarm.bind.quests-screen", "quests");
//    Map<String, Quest> quests = new HashMap<>();
    GridLayout container = new GridLayout(LayoutPriority.HORIZONTAL, 0, 2, 20)
            .setSize(new V3(840, 420));
    QuestScreen questScreen = new QuestScreen(getKey());

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
//        modTransferManager.registerChannel("bss:add_quest", this::addQuest);
//        modTransferManager.registerChannel("bss:update_quests", this::updateQuests);
//        modTransferManager.registerChannel("bss:remove_quest", this::removeQuest);
    }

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
    public void onPress() {
//        CommandUtils.sendCommand("badges", !quests.isEmpty());
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        HotBarBind.super.onKeyBindingChange(newKey);
        questScreen.setKey(newKey);
    }

}
