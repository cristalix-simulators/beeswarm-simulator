package dev.matswuuu.beeswarm.mod.screen.quest;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.element.hud.bind.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.lwjgl.input.Keyboard;

import java.util.Collection;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestManager implements Manager, HotBarBind {

    OverlayBindElement element =
            new HotBarBindElement(2, Keyboard.KEY_2, "beeswarm.bind.quests-screen", "quests");

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                MessageChannel.QUEST_SCREEN_OPEN,
                QuestElement.class, this::openScreen
        );
    }

    private void openScreen(Collection<QuestElement> quests) {
        new QuestScreen(getKey(), quests).open();
    }

    @Override
    public void onPress() {
        CommandUtils.sendCommand("quests");
    }

}
