package dev.matswuuu.beeswarm.item.modifier.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierMenu;
import dev.matswuuu.beeswarm.payload.item.modifier.RequestOpenModificationMenuPayload;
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
public class RequestOpenItemModificationMenuPayloadListener
        implements PayloadListener<RequestOpenModificationMenuPayload> {

    ItemModifierMenu itemModifierMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.REQUEST_OPEN_ITEM_MODIFICATION_MENU;
    }

    @Override
    public void onMessage(Player player, RequestOpenModificationMenuPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var part = payload.getPart();
        itemModifierMenu.open(gamePlayer, part);
    }

}
