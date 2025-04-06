package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.structure.blender.BlenderService;
import dev.matswuuu.beeswarm.structure.blender.message.BlenderCraftMessage;
import dev.matswuuu.beeswarm.structure.blender.message.BlenderSpeedMessage;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerBlenderSpeedMessageListener
        implements MessageListener<BlenderSpeedMessage> {

    BlenderService blenderService;

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_SPEED;
    }

    @Override
    public void onPacketReceived(BlenderSpeedMessage packet) {
        var gamePlayer = packet.<User>getGamePlayer();
        var structureName = packet.getStructureName();
        blenderService.speedCraft(gamePlayer, structureName);
    }

}
