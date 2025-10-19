package dev.matswuuu.beeswarm.item.inventory.command;

import dev.matswuuu.beeswarm.item.inventory.InventoryMenu;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Command(
        aliases = "inventory"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryCommand {

    InventoryMenu inventoryMenu;

    @Cooldown(value = 1, id = "inventory-menu")
    @CommandHandler
    public void execute(@Sender User gamePlayer) {
        inventoryMenu.open(gamePlayer);
    }

}
