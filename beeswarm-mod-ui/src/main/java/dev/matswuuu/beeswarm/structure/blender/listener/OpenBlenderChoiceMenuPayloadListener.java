package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.structure.blender.element.BlenderSelectionScreen;
import dev.matswuuu.beeswarm.structure.blender.payload.OpenBlenderChoiceMenuPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class OpenBlenderChoiceMenuPayloadListener
        implements PayloadListener<OpenBlenderChoiceMenuPayload> {

    @Override
    public Class<OpenBlenderChoiceMenuPayload> getObjectType() {
        return OpenBlenderChoiceMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_OPEN_CHOICE_SCREEN;
    }

    @Override
    public void onMessageReceived(OpenBlenderChoiceMenuPayload payload) {
        val structureName = payload.getStructureName();
        val recipes = payload.getRecipes();
        val craftingItems = payload.getCraftingItems();
        val playerItems = payload.getPlayerItems();
        new BlenderSelectionScreen(structureName, recipes, craftingItems, playerItems).open();
    }

}
