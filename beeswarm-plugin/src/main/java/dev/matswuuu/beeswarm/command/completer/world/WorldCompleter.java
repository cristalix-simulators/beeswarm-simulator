package dev.matswuuu.beeswarm.command.completer.world;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.BeeSwarmWorld;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.TabCompleter;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@TabCompleter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorldCompleter {

    BeeSwarmWorldService beeSwarmWorldService;

    @CompleterHandler
    public List<String> complete(@Sender User user) {
        return beeSwarmWorldService.getAccessibleWorlds(user).stream()
                .map(BeeSwarmWorld::getName)
                .toList();
    }

}