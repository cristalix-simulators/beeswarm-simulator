package dev.matswuuu.beeswarm.item.command;

import dev.matswuuu.beeswarm.command.completer.item.ItemCompleter;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.data.item.usable.UsableItem;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.item.inventory.InventoryMenu;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@SubCommand(
        parent = ItemCommand.class,
        value = @Command(
                aliases = "use"
        )
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemUseCommand {

    InventoryMenu inventoryMenu;

    @Cooldown(value = 500, id = "item-use", timeUnit = TimeUnit.MILLISECONDS)
    @CommandHandler
    public void execute(@Sender User gamePlayer,
                        @Completer(ItemCompleter.class) String itemName) {
        var item = gamePlayer.getItems().get(itemName);
        if (item == null) return;
        if (!(item instanceof UsableItem)) return;

        var event = new UserActivateUsableItemEvent<>(gamePlayer, item, -1);
        event.callEvent();
        if (event.getAmount() != 0) { // If event is not cancelled
            new UserCompleteTaskEvent(gamePlayer, QuestRequirement.USE_ITEM, itemName, 1).callEvent();
            inventoryMenu.updateItem(gamePlayer, itemName);
            log.info("{} used {}:{}", gamePlayer.getId(), itemName, 1);
        }
    }

}
