package dev.matswuuu.beeswarm.command.admin;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.ArgName;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.*;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Random;

@Command(
        aliases = "item",
        permissions = "beeswarm.admin",
        executable = false
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ItemCommand {

    UserRepository userRepository;
    Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson;

    @SubCommand(
            parent = ItemCommand.class,
            value = @Command(
                    aliases = "clear",
                    description = "beeswarm.command.item.clear.description", 
                    permissions = "beeswarm.admin"
            )
    )
    public void clearItem(@Sender CommandSender sender,
                          @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                          @ArgName("item") @Completer(ItemCompleter.class) @NotNullValue String itemName) {
        var targetItems = target.getItems();
        var amount = targetItems.containsKey(itemName) ? targetItems.get(itemName).getAmount() : 0;
        userRepository.changeItemAmount(target, itemName, amount);
        log.info("{} cleared {}'s item {}", sender.getName(), target.getId(), itemName);
    }

    @SubCommand(
            parent = ItemCommand.class,
            value = @Command(
                    aliases = "clearall",
                    permissions = "beeswarm.admin"
            )
    )
    public void clearAllItems(@Sender CommandSender sender,
                              @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User target) {
        for (var item : target.getItems().values())
            userRepository.changeItemAmount(target, item, -item.getAmount());
        log.info("{} cleared all {}'s items", sender.getName(), target.getId());
    }
    
    @SubCommand(
            parent = ItemCommand.class,
            value = @Command(
                    aliases = "additem",
                    permissions = "beeswarm.admin"
            ) 
    )
    public void addItem(@Sender CommandSender sender,
                        @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                        @ArgName("item") @Completer(ItemCompleter.class) @NotNullValue String itemName,
                        @ArgName("amount") long amount) {
        userRepository.changeItemAmount(target, itemName, amount);
    }

    @SubCommand(
            parent = ItemCommand.class,
            value = @Command(
                    aliases = "addall",
                    permissions = "beeswarm.admin"
            )
    )
    public void addAllItems(@Sender CommandSender sender,
                            @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                            @DefaultValue long amount) {
        var random = new Random();
        for (var item : itemsJson.keySet())
            userRepository.changeItemAmount(target, item,
                    amount <= 0 ? random.nextInt(1, 100) : amount);

        log.info("{} added all items to {}", sender.getName(), target.getPlayer().getName());
    }

}
