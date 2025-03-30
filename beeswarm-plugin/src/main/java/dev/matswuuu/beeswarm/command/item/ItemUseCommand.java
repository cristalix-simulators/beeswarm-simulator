package dev.matswuuu.beeswarm.command.item;

import dev.matswuuu.beeswarm.command.completer.item.ItemCompleter;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.item.Equipable;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = ItemCommand.class,
        value = @Command(
                aliases = "use"
        )
)
@Component
@Slf4j
public class ItemUseCommand {

    @CommandHandler
    public void execute(@Sender User gamePlayer,
                        @Completer(ItemCompleter.class) String itemName,
                        int amount) {
        if (amount <= 0) return;

        var item = gamePlayer.getItems().get(itemName);
        if (item == null) return;
        if (item.getAmount() < amount) return;
        if (!(item instanceof UsableItem)) return;

        // todo: Replace with the real amount
        amount = 1;

        var event = new UserActivateUsableItemEvent<>(gamePlayer, item, -amount);
        event.callEvent();
        if (event.getAmount() != 0) { // If event is not cancelled
            log.info("{} used {}:{}", gamePlayer.getId(), itemName, amount);
        }
    }

}
