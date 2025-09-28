package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.structure.blender.element.BlenderCraftingMenu;
import dev.matswuuu.beeswarm.structure.blender.payload.OpenBlenderCraftingMenuPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenBlenderCraftingScreenMessageListener
        implements PayloadListener<OpenBlenderCraftingMenuPayload> {

    @Override
    public Class<OpenBlenderCraftingMenuPayload> getObjectType() {
        return OpenBlenderCraftingMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_OPEN_CRAFTING_SCREEN;
    }

    @Override
    public void onMessageReceived(OpenBlenderCraftingMenuPayload payload) {
        val structureName = payload.getStructureName();
        val craftingItem = payload.getBlenderItem();
        val recipe = payload.getBlenderRecipe();
        val screen = new BlenderCraftingMenu(structureName, craftingItem, recipe);
        screen.open();
    }

}
