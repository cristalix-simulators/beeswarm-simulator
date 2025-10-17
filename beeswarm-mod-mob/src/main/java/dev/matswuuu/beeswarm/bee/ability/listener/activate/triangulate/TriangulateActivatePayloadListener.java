package dev.matswuuu.beeswarm.bee.ability.listener.activate.triangulate;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.payload.bee.ability.triangulate.TriangulateActivatePayload;
import dev.matswuuu.beeswarm.payload.bee.ability.triangulate.TriangulateCollectPayload;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TriangulateActivatePayloadListener
        implements PayloadListener<TriangulateActivatePayload> {

    BeeService beeService;

    @Override
    public Class<TriangulateActivatePayload> getObjectType() {
        return TriangulateActivatePayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.TRIANGULATE_ACTIVATE;
    }

    @Override
    public void onMessageReceived(TriangulateActivatePayload payload) {
        val beeIndex = payload.getBeeIndex();
        val entity = beeService.getBee(beeIndex).getEntity();
        val tokenPos = payload.getTokenPos();
        val duration = payload.getDuration();

        val triangle = new Triangulate()
                .setColor(Palette.YELLOW_LIGHT)
                .setPos1(new V3(tokenPos.getX(), tokenPos.getY() + 1.1, tokenPos.getZ()))
                .setEntity(entity);
        WorldContext.add(triangle);
        Enginex.getTimerManager().after(duration, task -> {
            WorldContext.remove(triangle);
            val beePos = new dev.matswuuu.beeswarm.util.V3(entity.getX(), entity.getY(), entity.getZ());
            val sendPayload = new TriangulateCollectPayload(beeIndex, beePos);
            MessageService.get().sendJson(MessageChannel.TRIANGULATE_COLLECT, sendPayload);
        });
    }

}
