package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.structure.blender.element.BlenderCraftingScreen;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.chat.ChatSend;
import ru.cristalix.enginex.Enginex;

@Component
public class Test implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
        });
    }

}
