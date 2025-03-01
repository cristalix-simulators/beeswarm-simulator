package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.element.PlayerRenderElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.chat.ChatSend;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.element.model.WorldBedrockModel;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

@Component
public class Test implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
            val world = Enginex.getWorld();
            val entityProvider = Enginex.getClientApi().entityProvider();

            val entity = entityProvider.newEntity(EntityProvider.ARMOR_STAND, world);
            entity.teleport(0, 105, 0);
            entity.getCustomNbt().put("bedrockModel", "bedrock/entity/snail.zip");
            System.out.println(entity.getCustomNbt());
            world.spawnEntity(entity);

//            val m = new WorldBedrockModel("bedrock/entity/snail.zip");
//            m.setPos(new V3(0, 105, 0));
//            m.setWorldRenderDistance(-1);
//            m.setEnableFrustumCulling(false);
//            WorldContext.add(m);

//            val d = new PlayerRenderElement();
//            d.setPos(new V3(500, 500));
//            new GuiScreen().addChild(d).open();
        });
    }

}
