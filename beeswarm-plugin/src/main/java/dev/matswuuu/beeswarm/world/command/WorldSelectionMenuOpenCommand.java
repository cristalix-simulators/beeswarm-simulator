package dev.matswuuu.beeswarm.world.command;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.command.completer.world.WorldCompleter;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.menu.WorldSelectionMenu;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Command(
        aliases = "world-menu",
        description = I18N.BEESWARM_COMMAND_WORLD_DESCRIPTION
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorldSelectionMenuOpenCommand {

    WorldSelectionMenu worldSelectionMenu;

    @Cooldown(value = 1, id = "world-menu")
    @CommandHandler
    public void execute(@Sender User sender) {
        worldSelectionMenu.open(sender);
    }

}
