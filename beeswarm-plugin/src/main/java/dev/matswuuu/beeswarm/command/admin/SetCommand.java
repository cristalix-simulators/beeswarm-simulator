package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.ArgName;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.NotNullValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Range;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.command.CommandSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Command(
        aliases = "set",
        permissions = "beeswarm.admin",
        executable = false
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SetCommand {

    UserRepository userRepository;

    @SubCommand(
            parent = SetCommand.class,
            value = @Command(
                    aliases = "pollen",
                    description = "beeswarm.command.pollen.description",
                    permissions = "beeswarm.admin"
            )
    )
    public void setPollen(@Sender CommandSender sender,
                          @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User user,
                          @ArgName("amount") @Range(min = 0) long amount) {
        user.setPollen(amount);
        sender.sendMessage(I18n.SUCCESSFUL);
        log.info("{} set pollen for {}", sender.getName(), user.getId());
    }

    @SubCommand(
            parent = SetCommand.class,
            value = @Command(
                    aliases = "honey",
                    description = "beeswarm.command.honey.description",
                    permissions = "beeswarm.admin"
            )
    )
    public void setHoney(@Sender CommandSender sender,
                         @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User user,
                         @ArgName("amount") @Range(min = 0) long amount) {
        user.setHoney(amount);
        sender.sendMessage(I18n.SUCCESSFUL);
        log.info("{} set honey for {}", sender.getName(), user.getId());
    }

    @SubCommand(
            parent = SetCommand.class,
            value = @Command(
                    aliases = "item",
                    description = "beeswarm.command.item.description",
                    permissions = "beeswarm.admin"
            )
    )
    public void setItem(@Sender CommandSender sender,
                        @ArgName("target") @Completer(PlayerCompleterHandler.class) @PlayerOnline User user,
                        @ArgName("item") @Completer(ItemCompleter.class) @NotNullValue AbstractItem item,
                        @ArgName("amount") @Range(min = 0) long amount) {
        var userItems = user.getItems();
        if (userItems.containsKey(item)) userRepository.changeItemAmount(user, item, -userItems.get(item));
        userRepository.changeItemAmount(user, item, amount);
        sender.sendMessage(I18n.SUCCESSFUL);
        log.info("{} set item {} for {}", item.getName(), sender.getName(), user.getId());
    }

}
