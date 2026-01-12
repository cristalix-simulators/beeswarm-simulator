package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletConfiguration;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierService;
import dev.matswuuu.beeswarm.payload.amulet.remove.ChangeAmuletsPayload;
import dev.matswuuu.beeswarm.payload.item.change.ChangeModifiersPayload;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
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

import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ChangeAmuletsPayloadListener
        implements PayloadListener<ChangeAmuletsPayload> {

    ItemService itemService;
    BeeSwarmGamePlayerService playerService;
    AmuletConfiguration amuletConfiguration;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_REMOVE;
    }

    @Override
    public void onMessage(Player player, ChangeAmuletsPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var items = gamePlayer.getItems();
        var amulets = payload.getAmuletNames().stream()
                .map(items::remove)
                .map(Amulet.class::cast)
                .collect(Collectors.toSet());

        if (amulets.contains(null)) {
            return;
        }

        for (var amulet : amulets) {
            var reward = amuletConfiguration.getChangeReward().get(amulet.getId());
            playerService.addItems(gamePlayer, reward, 1);
        }
    }

}
