package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;


@Command(
        aliases = "stats",
        permissions = "beeswarm.command.util.stats"
)
@Component
public class GetStatsCommand {

    @CommandHandler
    public void execute(@Sender Player sender,
                        @Completer(PlayerCompleterHandler.class) User target) {
        var string=  target.getStatMap().entrySet().stream()
                .map(e -> "%s - %s".formatted(e.getKey(), e.getValue().getValue()))
                .collect(Collectors.joining("\n"));
        sender.sendMessage(string);
    }

}