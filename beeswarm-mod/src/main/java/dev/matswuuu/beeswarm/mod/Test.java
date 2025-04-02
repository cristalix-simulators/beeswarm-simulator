package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.event.chat.ChatSend;
import ru.cristalix.enginex.Enginex;

@Component
public class Test implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
//            new BlenderSelectionScreen(CollectionUtils.listOf("blueberry", "strawberry", "star-treat")).open();
        });
    }

}
