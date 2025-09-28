package dev.matswuuu.beeswarm.amulet.listener.equip;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.AmuletService;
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
public class ChangeAmuletPayloadListener implements PayloadListener<ChangeAmuletPayload> {

    AmuletService amuletService;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_CHANGE;
    }

    @Override
    public void onMessage(Player player, ChangeAmuletPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var amuletType = payload.getAmuletType();
        amuletService.changeAmulet(gamePlayer, amuletType);
    }

}
