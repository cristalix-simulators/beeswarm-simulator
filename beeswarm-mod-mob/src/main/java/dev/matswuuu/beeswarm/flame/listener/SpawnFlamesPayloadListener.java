package dev.matswuuu.beeswarm.flame.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.flame.Flame;
import dev.matswuuu.beeswarm.flame.FlameService;
import dev.matswuuu.beeswarm.flame.payload.SpawnFlamesPayload;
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
public class SpawnFlamesPayloadListener implements PayloadListener<SpawnFlamesPayload> {

    FlameService flameService;

    @Override
    public Class<SpawnFlamesPayload> getObjectType() {
        return SpawnFlamesPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.FLAME_SPAWN;
    }

    @Override
    public void onMessageReceived(SpawnFlamesPayload payload) {
        for (val flameData : payload.getFlames()) {
            val pos = flameData.getPos();
            val v3 = new V3(pos[0] + 0.5, pos[1] + 0.4, pos[2] + 0.5);
            val removeTime = flameData.getRemoveTime();
            val flame = new Flame(v3, 0.4, removeTime);
            flameService.spawnFlame(flame);
        }
    }

}
