package dev.matswuuu.beeswarm.item.command.admin;

import dev.matswuuu.beeswarm.item.command.ItemCommand;
import dev.matswuuu.beeswarm.item.ItemService;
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
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = ItemCommand.class,
        value = @Command(
                aliases = "add-all",
                permissions = "beeswarm.item.add-all"
        )
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemAdminAddAllCommand {

    ItemService itemService;
    BeeSwarmGamePlayerService playerService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                        long amount) {
        var limitedItems = target.getLimitedItemsPurchased();
        for (var itemName : itemService.getItemNames()) {
            if (itemName.contains("amulet")) continue;
            var a = amount == 0 ? RandomUtils.nextInt(1, 100) : amount;
            playerService.addItem(target, itemName, a);
            limitedItems.merge(itemName, 1L, Long::sum);
        }

        log.info("{} added all items to {}", sender.getName(), target.getPlayer().getName());
    }

}
