package dev.matswuuu.beeswarm.item.modifier.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierService;
import dev.matswuuu.beeswarm.payload.item.modifier.SetItemModifierPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SetItemModifierPayloadListener implements PayloadListener<SetItemModifierPayload> {

    private static final int MAX_SLOT = 7 - 1;
    private static final int DONATE_SLOT = 6;

    ItemModifierService itemModifierService;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.SET_ITEM_MODIFIER;
    }

    @Override
    public void onMessage(Player player, SetItemModifierPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var slotIndex = payload.getSlotIndex();
        var targetItemName = payload.getTargetItemName();
        var modifierName = payload.getModifierName();

        if (slotIndex > MAX_SLOT) {
            log.error("VIOLATION. Slot is out of range for player {}", gamePlayer.getId());
            return;
        }

        if (slotIndex == DONATE_SLOT && !gamePlayer.getPurchasedDonateItems().contains("modifier-slot")) {
            log.error("VIOLATION. {} didn't buy additional modifier slot", gamePlayer.getId());
            return;
        }

        var items = gamePlayer.getItems();
        var targetItem = (EquipableItem) items.get(targetItemName);
        if (targetItem == null) {
            log.error("VIOLATION. Equipable item with name {} for player {} not found", targetItemName, gamePlayer.getId());
            return;
        }

        // If modifier was removed
        if (modifierName == null) {
            itemModifierService.removeItemModifier(gamePlayer, slotIndex, targetItem);
        } else {
            var modifier = (ItemModifier) items.get(modifierName);
            if (modifier == null) {
                log.error("VIOLATION. Item modifier with name {} for player {} not found", modifierName, gamePlayer.getId());
                return;
            }

            itemModifierService.setItemModifier(gamePlayer, slotIndex, targetItem, modifier);
        }
    }

}
