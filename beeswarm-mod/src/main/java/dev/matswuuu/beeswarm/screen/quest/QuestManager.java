package dev.matswuuu.beeswarm.screen.quest;

import dev.matswuuu.beeswarm.hud.bind.overlay.OverlayBindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBindElement;
import dev.matswuuu.beeswarm.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestManager implements Manager, HotBarBind {

    @Getter
    OverlayBindElement element =
            new HotBarBindElement(2, Keyboard.KEY_2, "beeswarm.bind.quests-screen", "quests");

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel("bss:quests-screen",
                Quest.class, this::openScreen);
    }

    private void openScreen(Collection<Quest> quests) {
        new QuestScreen(getKey(), quests).open();
    }

    @Override
    public void onPress() {
        CommandUtils.sendCommand("badges");
    }

}
