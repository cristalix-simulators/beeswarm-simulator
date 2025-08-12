package dev.matswuuu.beeswarm.bubble.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bubble.Bubble;
import dev.matswuuu.beeswarm.bubble.BubbleService;
import dev.matswuuu.beeswarm.bubble.payload.SpawnBubblesPayload;
import dev.matswuuu.beeswarm.flame.Flame;
import dev.matswuuu.beeswarm.flame.FlameService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SpawnBubblesPayloadListener implements PayloadListener<SpawnBubblesPayload> {

    BubbleService bubbleService;

    @Override
    public Class<SpawnBubblesPayload> getObjectType() {
        return SpawnBubblesPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.BUBBLE_SPAWN;
    }

    @Override
    public void onMessageReceived(SpawnBubblesPayload payload) {
        for (val bubbleData : payload.getBubbles()) {
            val pos = bubbleData.getPos();
            val v3 = new V3(pos[0] + 0.5, pos[1] + 0.4, pos[2] + 0.5);
            val removeTime = bubbleData.getRemoveTime();
            val bubble = new Bubble(v3, removeTime);
            bubbleService.spawnBubble(bubble);
        }
    }

}
