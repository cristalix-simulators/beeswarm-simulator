package dev.matswuuu.beeswarm.booster.command;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.command.completer.BoosterNameCompleter;
import dev.matswuuu.beeswarm.booster.command.completer.BoosterTypeCompleter;
import dev.matswuuu.beeswarm.booster.service.BoosterService;
import dev.matswuuu.beeswarm.stat.StatNameCompleter;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@SubCommand(
        parent = BoosterCommand.class,
        value = @Command(
                aliases = "start",
                permissions = BoosterCommand.PERMISSION
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterStartCommand {

    BoosterService boosterService;

    @CommandHandler
    public void execute(@Sender Player player,
                        @Completer(BoosterNameCompleter.class) String boosterName,
                        @Completer(BoosterTypeCompleter.class) Booster.Type boosterType,
                        Duration boosterDuration,
                        @Completer(StatNameCompleter.class) String buff,
                        float value,
                        @DefaultValue UUID buyer) {
        var booster = Booster.builder()
                .name(boosterName)
                .type(boosterType)
                .buyer(buyer == null ? player.getUniqueId() : buyer)
                .endTime(boosterDuration.toMillis())
                .buff(buff)
                .value(value)
                .build();
        boosterService.startBooster(booster);
    }

}
