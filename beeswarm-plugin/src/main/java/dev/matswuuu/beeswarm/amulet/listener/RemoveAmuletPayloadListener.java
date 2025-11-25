package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.payload.amulet.remove.RemoveAmuletPayload;
import dev.matswuuu.beeswarm.payload.amulet.stash.ChangeAmuletPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RemoveAmuletPayloadListener implements PayloadListener<RemoveAmuletPayload> {

    AmuletService amuletService;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_REMOVE;
    }

    @Override
    public void onMessage(Player player, RemoveAmuletPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var amuletType = payload.getAmuletType();
        amuletService.removeAmulet(gamePlayer, amuletType);
    }

}
