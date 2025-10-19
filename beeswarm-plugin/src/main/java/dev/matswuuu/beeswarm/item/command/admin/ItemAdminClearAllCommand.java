package dev.matswuuu.beeswarm.item.command.admin;

import dev.matswuuu.beeswarm.item.command.ItemCommand;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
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
                permissions = "beeswarm.item.clear-all"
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
        var limitedItems = target.getLimitedItemsPurchased();
        for (var item : Set.copyOf(target.getItems().values())) {
            playerService.addItem(target, item, -item.getAmount());
            limitedItems.remove(item.getName());
        }
        log.info("{} cleared all {}'s items", sender.getName(), target.getId());
    }

}
