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
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

import java.util.Set;

@SubCommand(
        parent = ItemCommand.class,
        value = @Command(
                aliases = "clear-all",
                permissions = "beeswarm.admin"
        )
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemAdminClearAllCommand {

    BeeSwarmGamePlayerService playerService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) @PlayerOnline User target) {
        for (var item : Set.copyOf(target.getItems().values())) {
            playerService.addItem(target, item, -item.getAmount());
        }
        log.info("{} cleared all {}'s items", sender.getName(), target.getId());
    }

}
