package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.screen.shop.small.SmallShopItemElement;
import dev.matswuuu.mod.codegen.annotation.JsonElement;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import gg.cristalix.particle.system.ParticleData;
import ru.cristalix.enginex.Enginex;

public class Test implements Manager {

//    @JsonElement("/ui/shop/small/small-shop.json")
//    SmallShopItemElement item;

    @Override
    public void initialize() {
        Enginex.registerEvent(GameTickPre.class, event -> {
        });
    }

}
