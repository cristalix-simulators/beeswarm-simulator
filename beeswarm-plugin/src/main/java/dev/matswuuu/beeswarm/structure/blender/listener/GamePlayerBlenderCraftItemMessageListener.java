package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.structure.blender.BlenderScreenService;
import dev.matswuuu.beeswarm.structure.blender.BlenderService;
import dev.matswuuu.beeswarm.structure.blender.message.BlenderCraftMessage;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerBlenderCraftItemMessageListener
        implements MessageListener<BlenderCraftMessage> {

    BlenderService blenderService;
    BlenderScreenService blenderScreenService;

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_CRAFT_ITEM;
    }

    @Override
    public void onPacketReceived(BlenderCraftMessage packet) {
        var gamePlayer = packet.<User>getGamePlayer();
        var structureName = packet.getStructureName();
        var itemName = packet.getItemName();
        var amount = packet.getAmount();

        var craftingItem = blenderService.getCraftingItem(structureName, itemName);
        var blenderItem = blenderService.craft(gamePlayer, craftingItem, amount);
        if (blenderItem != null) {
            blenderScreenService.open(gamePlayer, structureName);
        }
    }

}
