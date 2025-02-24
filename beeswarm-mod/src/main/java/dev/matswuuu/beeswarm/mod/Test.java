package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.element.PlayerRenderElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.chat.ChatSend;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.util.math.V3;

@Component
public class Test implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
//            val d = new PlayerRenderElement();
//            d.setPos(new V3(500, 500));
//            new GuiScreen().addChild(d).open();
        });
    }

}
