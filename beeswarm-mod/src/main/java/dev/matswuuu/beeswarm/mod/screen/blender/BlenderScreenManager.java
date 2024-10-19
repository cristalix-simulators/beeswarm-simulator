package dev.matswuuu.beeswarm.mod.screen.blender;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.BlenderItemReader;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.Collection;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class BlenderScreenManager implements Manager {

    BlenderChoiceScreen choiceScreen;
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
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(new BlenderItemReader());
    }

    @Override
    public void initialize() {
        val jsonContext = Enginex.getJsonSerializer().createEmptyContext();
        jsonContext.addComponent("blender-choice-screen", new BlenderChoiceScreen());
        jsonContext.addComponent("blender-selection-screen", new BlenderSelectionScreen());
        jsonContext.addComponent("blender-craft-screen", new BlenderCraftScreen());

        val jsonSerializer = Enginex.getJsonSerializer();
        choiceScreen = (BlenderChoiceScreen)
                jsonSerializer.fromJson("ui/blender/blender-choice-screen.json", jsonContext);
        craftScreen = (BlenderCraftScreen)
                jsonSerializer.fromJson("ui/blender/blender-craft-screen.json", jsonContext);
    }

    private void isChoiceScreenLoaded() {
        if (choiceScreen.isLoaded())
            choiceScreen.open(0);
        else
            ModTransferManager.get().send(ModTransferChannel.BLENDER_REQUEST_CHOICE_SCREEN_LOAD);
    }

    private void isCraftScreenLoaded() {
        if (craftScreen.isLoaded())
            craftScreen.open();
        else
            ModTransferManager.get().send(ModTransferChannel.BLENDER_REQUEST_CRAFT_SCREEN_LOAD);
    }

    private void loadChoiceScreen(Collection<BlenderItem> items) {
        choiceScreen.setBlenderItems((List<BlenderItem>) items);
        choiceScreen.open(0);
    }

    private void loadCraftScreen(AdvancedByteBuf data) {
        craftScreen.setTimeStarted(data.readLong())
                .setItemName(data.readString())
                .setAmount(data.readLong())
                .open();
    }

}
