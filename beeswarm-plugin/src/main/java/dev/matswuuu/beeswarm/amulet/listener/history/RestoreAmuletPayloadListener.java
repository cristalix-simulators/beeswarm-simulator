package dev.matswuuu.beeswarm.amulet.listener.history;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.menu.AmuletHistoryMenu;
import dev.matswuuu.beeswarm.payload.amulet.history.RestoreAmuletPayload;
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
public class RestoreAmuletPayloadListener implements PayloadListener<RestoreAmuletPayload> {

    AmuletHistoryMenu amuletHistoryMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_RESTORE;
    }

    @Override
    public void onMessage(Player player, RestoreAmuletPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var amuletIndex = payload.getAmuletIndex();
        amuletHistoryMenu.restoreAmulet(gamePlayer, amuletIndex);
    }

}
