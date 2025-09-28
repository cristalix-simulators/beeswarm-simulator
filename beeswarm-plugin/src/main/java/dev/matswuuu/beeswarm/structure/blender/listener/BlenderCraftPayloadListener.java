package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.structure.blender.BlenderMenu;
import dev.matswuuu.beeswarm.structure.blender.BlenderService;
import dev.matswuuu.beeswarm.structure.blender.payload.BlenderCraftPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BlenderCraftPayloadListener implements PayloadListener<BlenderCraftPayload> {

    BlenderService blenderService;
    BlenderMenu blenderMenu;

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_CRAFT_ITEM;
    }

    @Override
    public void onMessage(Player player, BlenderCraftPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var structureName = payload.getStructureName();
        var itemName = payload.getItemName();
        var amount = payload.getAmount();

        var craftingItem = blenderService.getCraftingItem(structureName, itemName);
        var blenderItem = blenderService.craft(gamePlayer, craftingItem, amount);
        if (blenderItem != null) {
            blenderMenu.open(gamePlayer, structureName);
        }
    }

}
