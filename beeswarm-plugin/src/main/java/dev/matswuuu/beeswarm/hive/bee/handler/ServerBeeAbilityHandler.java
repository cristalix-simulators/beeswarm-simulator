package dev.matswuuu.beeswarm.hive.bee.handler;

import dev.matswuuu.beeswarm.controller.bee.handler.BeeAbilityHandler;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.util.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServerBeeAbilityHandler extends BeeAbilityHandler {

    List<V3> spawnArea = BeeEntityController.getArea(7);

    public ServerBeeAbilityHandler(BeeEntityController beeEntityController) {
        super(beeEntityController);
    }

    @Override
    protected V3 getToken(UUID playerId, int beeIndex) {
//        var user = UserUtil.getUser(playerId);
//        var bee = user.getBees().get(beeIndex);
        return null;
    }

    @Override
    protected void spawnToken(UUID playerId, int beeIndex) {

    }

}
