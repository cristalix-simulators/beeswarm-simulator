package dev.matswuuu.beeswarm.item.modifier.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierService;
import dev.matswuuu.beeswarm.payload.item.change.ChangeModifiersPayload;
import dev.matswuuu.beeswarm.user.data.User;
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

import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ChangeModifiersPayloadListener
        implements PayloadListener<ChangeModifiersPayload> {

    ItemModifierService itemModifierService;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.CHANGE_MODIFIERS;
    }

    @Override
    public void onMessage(Player player, ChangeModifiersPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var items = gamePlayer.getItems();
        var modifiers = payload.getModifierNames().stream()
                .map(items::remove)
                .map(ItemModifier.class::cast)
                .collect(Collectors.toSet());

        if (modifiers.contains(null)) {
            log.error("VIOLATION. {} sent invalid name", gamePlayer.getId());
            return;
        }

        itemModifierService.exchangeModifiers(gamePlayer, modifiers);
    }

}
