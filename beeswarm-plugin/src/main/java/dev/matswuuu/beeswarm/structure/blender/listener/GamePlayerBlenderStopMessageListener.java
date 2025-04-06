package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.structure.blender.BlenderScreenService;
import dev.matswuuu.beeswarm.structure.blender.BlenderService;
import dev.matswuuu.beeswarm.structure.blender.message.BlenderCraftMessage;
import dev.matswuuu.beeswarm.structure.blender.message.BlenderStopMessage;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerBlenderStopMessageListener
        implements MessageListener<BlenderStopMessage> {

    BlenderService blenderService;
    BlenderScreenService blenderScreenService;

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_STOP;
    }

    @Override
    public void onPacketReceived(BlenderStopMessage packet) {
        var gamePlayer = packet.<User>getGamePlayer();
        var structureName = packet.getStructureName();
        blenderService.stopCraft(gamePlayer, structureName);
        blenderScreenService.open(gamePlayer, structureName);
    }

}
