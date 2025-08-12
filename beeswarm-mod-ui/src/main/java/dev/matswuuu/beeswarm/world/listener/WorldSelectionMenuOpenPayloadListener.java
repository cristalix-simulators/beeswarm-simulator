package dev.matswuuu.beeswarm.world.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hud.bind.BindConfiguration;
import dev.matswuuu.beeswarm.world.WorldElement;
import dev.matswuuu.beeswarm.world.WorldSelectionMenu;
import dev.matswuuu.beeswarm.world.payload.WorldSelectionMenuOpenPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorldSelectionMenuOpenPayloadListener
        implements PayloadListener<WorldSelectionMenuOpenPayload> {

    BindConfiguration bindConfiguration;

    @Override
    public Class<WorldSelectionMenuOpenPayload> getObjectType() {
        return WorldSelectionMenuOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.WORLD_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(WorldSelectionMenuOpenPayload payload) {
        val bind = bindConfiguration.getWorldsBind();
        val worlds = payload.getWorlds().stream()
                .map(worldData ->
                        new WorldElement(worldData.getName(),
                                worldData.getLocalizedName(),
                                worldData.getDescription(),
                                worldData.isUnlocked())
                )
                .collect(Collectors.toList());
        new WorldSelectionMenu(bind, worlds).open();
    }

}
