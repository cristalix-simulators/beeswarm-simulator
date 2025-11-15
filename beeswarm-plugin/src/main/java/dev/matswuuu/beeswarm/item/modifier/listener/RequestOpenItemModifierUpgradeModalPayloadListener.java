package dev.matswuuu.beeswarm.item.modifier.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.Modifiable;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierMenu;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierService;
import dev.matswuuu.beeswarm.payload.item.modifier.OpenItemModifierUpgradeModalPayload;
import dev.matswuuu.beeswarm.payload.item.modifier.RequestOpenItemModifierUpgradeModalPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RequestOpenItemModifierUpgradeModalPayloadListener
        implements PayloadListener<RequestOpenItemModifierUpgradeModalPayload> {

    ItemModifierMenu itemModifierMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.REQUEST_OPEN_MODIFIER_UPGRADE_MODAL;
    }

    @Override
    public void onMessage(Player player, RequestOpenItemModifierUpgradeModalPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var itemModifier = itemModifierMenu.getItemModifier(gamePlayer, payload.getModifierName());
        if (itemModifier == null) {
            log.error("VIOLATION. No item modifier '{}' found for player '{}'",
                    payload.getModifierName(), gamePlayer.getId());
            return;
        }

        itemModifierMenu.updateUpgradeModal(gamePlayer, itemModifier);
    }

}
