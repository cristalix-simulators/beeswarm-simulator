package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.structure.blender.BlenderMenu;
import dev.matswuuu.beeswarm.structure.blender.BlenderService;
import dev.matswuuu.beeswarm.structure.blender.payload.BlenderStopPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BlenderStopPayloadListener
        implements PayloadListener<BlenderStopPayload> {

    BlenderService blenderService;
    BlenderMenu blenderMenu;

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_STOP;
    }

    @Override
    public void onMessage(Player player, BlenderStopPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var structureName = payload.getStructureName();
        blenderService.stopCraft(gamePlayer, structureName);
        blenderMenu.open(gamePlayer, structureName);
    }

}
