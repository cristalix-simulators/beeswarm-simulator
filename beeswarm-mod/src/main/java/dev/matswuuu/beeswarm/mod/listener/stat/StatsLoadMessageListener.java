package dev.matswuuu.beeswarm.mod.listener.stat;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.stat.StatDefinition;
import dev.matswuuu.beeswarm.mod.service.stat.StatService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatsLoadMessageListener
        implements MessageListener<StatDefinition> {

    StatService statService;

    @Override
    public Class<StatDefinition> getObjectType() {
        return StatDefinition.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.STATS_LOAD;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<StatDefinition> object) {
        statService.setDefaultStatMap(object);
    }

}
