package dev.matswuuu.beeswarm.item.modifier.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.Modifiable;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierMenu;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierService;
import dev.matswuuu.beeswarm.payload.item.modifier.UpgradeItemModifierPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.MessageService;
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
public class UpgradeItemModifierPayloadListener
        implements PayloadListener<UpgradeItemModifierPayload> {

    ItemModifierService itemModifierService;
    ItemModifierMenu itemModifierMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.UPGRADE_ITEM_MODIFIER;
    }

    @Override
    public void onMessage(Player player, UpgradeItemModifierPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var itemModifier = itemModifierMenu.getItemModifier(gamePlayer, payload.getModifierName());
        if (itemModifier == null) {
            log.error("VIOLATION. No item modifier '{}' found for player '{}'",
                    payload.getModifierName(), gamePlayer.getId());
            return;
        }

        itemModifierService.upgradeModifier(gamePlayer, itemModifier);
        itemModifierMenu.updateUpgradeModal(gamePlayer, itemModifier);
    }

}
