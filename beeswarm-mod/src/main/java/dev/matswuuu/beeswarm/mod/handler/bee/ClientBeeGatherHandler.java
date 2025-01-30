package dev.matswuuu.beeswarm.mod.handler.bee;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeGatherHandler;
import dev.matswuuu.beeswarm.mod.service.bee.ClientBeeEntityController;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.module.Manager;

import java.util.UUID;

public class ClientBeeGatherHandler extends BeeGatherHandler implements Manager {

    @AutowiredBean
    ClientBeeEntityController beeEntityController;

    public ClientBeeGatherHandler(BeeEntityController beeEntityController) {
        super(beeEntityController);
    }

    @Override
    public void gather(UUID playerId, int beeIndex, V3 block) {
    }

}
