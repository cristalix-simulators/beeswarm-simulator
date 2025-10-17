package dev.matswuuu.beeswarm.bee.ability.listener.triangulate;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.bee.ability.triangulate.TriangulateCollectPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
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
public class TriangulateCollectPayloadListener
        implements PayloadListener<TriangulateCollectPayload> {

    TriangulateManager triangulateManager;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.TRIANGULATE_COLLECT;
    }

    @Override
    public void onMessage(Player player, TriangulateCollectPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var beeIndex = payload.getBeeIndex();
        var data = triangulateManager.getTriangleData(gamePlayer.getId(), beeIndex);
        if (data == null) return;

        var beePos = payload.getBeePos();
        triangulateManager.collect(gamePlayer, data, beeIndex, beePos);
    }

}
