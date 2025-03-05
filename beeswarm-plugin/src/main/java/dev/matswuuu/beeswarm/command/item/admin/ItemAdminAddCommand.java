package dev.matswuuu.beeswarm.command.item.admin;

import dev.matswuuu.beeswarm.command.completer.item.ItemCompleter;
import dev.matswuuu.beeswarm.command.item.ItemCommand;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.NotNullValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = ItemCommand.class,
        value = @Command(
                aliases = "add",
                permissions = "beeswarm.admin"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemAdminAddCommand {

    BeeSwarmGamePlayerService playerService;

    @CommandHandler
    public void execute(@Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                        @Completer(ItemCompleter.class) @NotNullValue String itemName,
                        long amount) {
        playerService.addItem(target, itemName, amount);
    }

}
