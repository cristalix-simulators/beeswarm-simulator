package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Command(
        aliases = "pollen",
        permissions = "beeswarm.admin",
        executable = false
)
@Component
@Slf4j
public class PollenCommand {

    @SubCommand(
            parent = PollenCommand.class,
            value = @Command(
                    aliases = "set",
                    permissions = "beeswarm.admin"
            )
    )
    public void set(@Sender CommandSender sender,
                    @Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                    double amount) {
        target.setPollen(amount);
        log.info("{} set {} pollen {}", sender.getName(), target.getId(), amount);
    }

    @SubCommand(
            parent = PollenCommand.class,
            value = @Command(
                    aliases = "get",
                    permissions = "beeswarm.admin"
            )
    )
    public void get(@Sender CommandSender sender,
                    @Completer(PlayerCompleterHandler.class) @PlayerOnline User target) {
        var targetName = target.getPlayer().getName();
        var honey = BigDecimal.valueOf(target.getPollen());
        sender.sendMessage(">>> %s pollen: %s".formatted(targetName, honey.toString()));
    }

}
