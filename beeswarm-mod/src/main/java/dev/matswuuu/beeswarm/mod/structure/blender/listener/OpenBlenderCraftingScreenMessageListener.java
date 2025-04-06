package dev.matswuuu.beeswarm.mod.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.beeswarm.mod.structure.blender.data.CraftingItemData;
import dev.matswuuu.beeswarm.mod.structure.blender.element.BlenderCraftingScreen;
import dev.matswuuu.beeswarm.mod.structure.blender.element.BlenderSelectionScreen;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenBlenderCraftingScreenMessageListener
        implements MessageListener<AdvancedByteBuf> {

    ItemService itemService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_OPEN_CRAFTING_SCREEN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val structureName = object.readString();
        val itemName = object.readString();
        val amount = object.readLong();
        val startTime = object.readLong();
        val itemCraftingTime = object.readLong();

        val screen = new BlenderCraftingScreen(structureName, itemName, amount, startTime, itemCraftingTime);
        screen.open();
    }

}
