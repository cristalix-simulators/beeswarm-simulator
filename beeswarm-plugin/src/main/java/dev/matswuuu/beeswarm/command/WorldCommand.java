package dev.matswuuu.beeswarm.command;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.command.completer.world.WorldCompleter;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Command(
        aliases = {"world", "spawn"},
        description = I18N.BEESWARM_COMMAND_WORLD_DESCRIPTION
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorldCommand {

    BeeSwarmWorldService beeSwarmWorldService;

    @Cooldown(value = 3, id = "world-teleport")
    @CommandHandler
    public void execute(@Sender User sender,
                        @Completer(WorldCompleter.class) String worldName) {
        if (!beeSwarmWorldService.teleportToSpawn(sender, worldName.toLowerCase()))
            I18n.sendTranslatableMessage(sender, I18N.BEESWARM_COMMAND_NOTENOUGHBEES);
    }

}
