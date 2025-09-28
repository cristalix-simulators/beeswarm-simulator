package dev.matswuuu.beeswarm.amulet.command;

import dev.matswuuu.beeswarm.amulet.menu.AmuletStashMenu;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = AmuletCommand.class,
        value = @Command(
                aliases = "stash"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StashAmuletCommand {

    AmuletStashMenu stashMenu;

    @Cooldown(value = 1, id = "amulet-stash-menu")
    @CommandHandler
    public void execute(@Sender User gamePlayer) {
        stashMenu.open(gamePlayer);
    }

}
