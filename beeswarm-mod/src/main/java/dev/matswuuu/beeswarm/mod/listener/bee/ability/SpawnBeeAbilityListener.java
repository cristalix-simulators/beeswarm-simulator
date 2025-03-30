package dev.matswuuu.beeswarm.mod.listener.bee.ability;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.token.Ability;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SpawnBeeAbilityListener implements MessageListener<Ability> {

    BeeService beeService;

    @Override
    public Class<Ability> getObjectType() {
        return Ability.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_BEE_TOKEN_SPAWN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, Ability object) {
        val bee = beeService.getBee(object.getBeeIndex());
        if (bee != null) bee.setToken(object);
    }

}
