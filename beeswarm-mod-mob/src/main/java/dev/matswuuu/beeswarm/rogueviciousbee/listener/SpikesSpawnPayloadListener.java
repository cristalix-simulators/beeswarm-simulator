package dev.matswuuu.beeswarm.rogueviciousbee.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.rogueviciousbee.RogueViciousBeeManager;
import dev.matswuuu.beeswarm.rogueviciousbee.Spike;
import dev.matswuuu.beeswarm.rogueviciousbee.payload.SpikesSpawnPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SpikesSpawnPayloadListener implements PayloadListener<SpikesSpawnPayload> {

    RogueViciousBeeManager rogueViciousBeeManager;

    @Override
    public Class<SpikesSpawnPayload> getObjectType() {
        return SpikesSpawnPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.ROGUE_VICIOUS_BEE_SPAWN_SPIKES;
    }

    @Override
    public void onMessageReceived(SpikesSpawnPayload payload) {
        for (val e : payload.getSpikes().entrySet()) {
            val worldName = e.getKey();
            val spikes = e.getValue().stream()
                    .map(v -> new Spike(worldName, v.getSpawnTime(), v.getRemoveTime(), v.getPos()))
                    .collect(Collectors.toSet());
            rogueViciousBeeManager.addSpikes(spikes);
        }
    }

}
