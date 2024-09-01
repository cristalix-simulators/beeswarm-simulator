package dev.matswuuu.beeswarm.screen.blender;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.item.ItemManager;
import dev.matswuuu.beeswarm.utils.ElementUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;

import java.util.Collection;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BlenderScreenManager implements Manager {

    static {
        Enginex.addComponent("blender-choice-screen", new BlenderChoiceScreen());
    }

    ItemManager itemManager;
    BlenderChoiceScreen choiceScreen = (BlenderChoiceScreen)
            Enginex.parseElementFromJson("ui/blender/blender-choice-screen.json");
    @NonFinal
    BlenderCraftScreen craftScreen;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.BLENDER_IS_CHOICE_SCREEN_LOADED,
                __ -> isChoiceScreenLoaded()
        );
        modTransferManager.registerChannel(
                ModTransferChannel.BLENDER_IS_CRAFT_SCREEN_LOADED,
                __ -> isCraftScreenLoaded()
        );
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.BLENDER_CHOICE_SCREEN_LOAD,
                BlenderItem.class, this::loadChoiceScreen
        );
        modTransferManager.registerChannel(
                ModTransferChannel.BLENDER_CRAFT_SCREEN_LOAD,
                this::loadCraftScreen
        );
    }

    @Override
    public void initialize() {
        choiceScreen.initialize();
    }

    private void isChoiceScreenLoaded() {
        if (choiceScreen.isLoaded())
            choiceScreen.open();
        else
            ModTransferManager.get().send(ModTransferChannel.BLENDER_REQUEST_CHOICE_SCREEN_LOAD);
    }

    private void isCraftScreenLoaded() {
        if (craftScreen.isLoaded())
            craftScreen.open();
        else
            ModTransferManager.get().send(ModTransferChannel.BLENDER_REQUEST_CHOICE_SCREEN_LOAD);
    }

    private void loadChoiceScreen(Collection<BlenderItem> items) {
        choiceScreen.setBlenderItems((List<BlenderItem>) items);
        choiceScreen.open();
    }

    private void loadCraftScreen(AdvancedByteBuf data) {

    }

}
