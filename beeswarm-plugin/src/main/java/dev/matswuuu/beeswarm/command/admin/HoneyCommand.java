package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.hive.PollenConversionService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Command(
        aliases = "honey",
        permissions = "beeswarm.admin",
        executable = false
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HoneyCommand {

    PollenConversionService pollenConversionService;

    @SubCommand(
            parent = HoneyCommand.class,
            value = @Command(
                    aliases = "add",
                    permissions = "beeswarm.admin"
            )
    )
    public void set(@Sender CommandSender sender,
                    @Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                    double amount) {
        pollenConversionService.instantConvert(target, amount);
        log.info("{} set {} honey {}", sender.getName(), target.getId(), amount);
    }

    @SubCommand(
            parent = HoneyCommand.class,
            value = @Command(
                    aliases = "direct-set",
                    permissions = "beeswarm.admin"
            )
    )
    public void directSet(@Sender CommandSender sender,
                          @Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                          double amount) {
        target.setHoney(amount);
        log.info("direct {} set {} honey {}", sender.getName(), target.getId(), amount);
    }

    @SubCommand(
            parent = HoneyCommand.class,
            value = @Command(
                    aliases = "get",
                    permissions = "beeswarm.admin"
            )
    )
    public void get(@Sender CommandSender sender,
                    @Completer(PlayerCompleterHandler.class) @PlayerOnline User target) {
        var targetName = target.getPlayer().getName();
        var honey = BigDecimal.valueOf(target.getHoney());
        sender.sendMessage(">>> %s honey: %s".formatted(targetName, honey.toString()));
    }

}
