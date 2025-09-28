package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.structure.blender.BlenderService;
import dev.matswuuu.beeswarm.structure.blender.payload.BlenderSpeedPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BlenderSpeedPayloadListener implements PayloadListener<BlenderSpeedPayload> {

    BlenderService blenderService;

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_SPEED;
    }

    @Override
    public void onMessage(Player player, BlenderSpeedPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var structureName = payload.getStructureName();
        blenderService.speedCraft(gamePlayer, structureName);
    }

}
