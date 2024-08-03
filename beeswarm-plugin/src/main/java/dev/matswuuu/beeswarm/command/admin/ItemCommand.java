package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.IndexedHashMap;
import dev.matswuuu.sprukkit.library.command.annotations.ArgName;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.*;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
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
    IndexedHashMap<String, AbstractItem> itemMap;

    @SubCommand(
            parent = ItemCommand.class,
            value = @Command(
                    aliases = "clear",
                    description = "beeswarm.command.item.clear.description", // todo: write
                    permissions = "beeswarm.admin"
            )
    )
    public void clearItem(@Sender CommandSender sender,
                          @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                          @ArgName("item") @Completer(ItemCompleter.class) @NotNullValue AbstractItem item) {
        var targetItems = target.getItems();
        userRepository.changeItemAmount(target, item, -targetItems.getOrDefault(item, 0L));
        log.info("{} cleared {}'s item {}", sender.getName(), target.getId(), item.getName());
    }

    @SubCommand(
            parent = ItemCommand.class,
            value = @Command(
                    aliases = "clearall",
                    description = "beeswarm.command.item.clear.description", // todo: write
                    permissions = "beeswarm.admin"
            )
    )
    public void clearAllItems(@Sender CommandSender sender,
                          @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User target) {
        for (var e : Map.copyOf(target.getItems()).entrySet())
            userRepository.changeItemAmount(target, e.getKey(), -e.getValue());
        log.info("{} cleared all {}'s items", sender.getName(), target.getId());
    }

    @SubCommand(
            parent = ItemCommand.class,
            value = @Command(
                    aliases = "addall",
                    description = "beeswarm.command.item.clear.description", // todo: write
                    permissions = "beeswarm.admin"
            )
    )
    public void addAllItems(@Sender CommandSender sender,
                            @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                            @DefaultValue long amount) {
        var random = new Random();
        for (var item : itemMap.values())
            userRepository.changeItemAmount(target, item,
                    amount <= 0 ? random.nextInt(1, 100) : amount);

        log.info("{} added all items to {}", sender.getName(), target.getPlayer().getName());
    }

}
