package dev.matswuuu.beeswarm.world.menu;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.BeeSwarmWorld;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.beeswarm.world.payload.WorldSelectionMenuOpenPayload;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorldSelectionMenu {

    MessageService messageService;
    BeeSwarmWorldService worldService;

    private WorldSelectionMenuOpenPayload.WorldData getWorldData(User gamePlayer, BeeSwarmWorld world) {
        var name = world.getName();
        var beesRequired = world.getBeesRequired();
        var localizedName = I18NPattern.WORLD_LOCALIZED_NAME_PATTERN.formatted(name);
        var description = beesRequired > 0 ?
                I18n.of(I18N.BEESWARM_WORLD_SCREEN_ACCESSIBLE_FROM, beesRequired) :
                I18N.BEESWARM_WORLD_SCREEN_ACCESSIBLE_FOR_ALL;

        return WorldSelectionMenuOpenPayload.WorldData.builder()
                .name(name)
                .localizedName(localizedName)
                .description(description)
                .unlocked(gamePlayer.getBees().getAmount() >= beesRequired)
                .build();
    }

    public void open(User gamePlayer) {
        var worlds = worldService.getWorlds().values().stream()
                .map(world -> getWorldData(gamePlayer, world))
                .toList();
        var payload = new WorldSelectionMenuOpenPayload(worlds);
        messageService.send(gamePlayer, MessageChannel.WORLD_MENU_OPEN, payload);
    }

}
