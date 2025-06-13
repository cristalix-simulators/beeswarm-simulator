package dev.matswuuu.beeswarm.booster.command;

import dev.matswuuu.beeswarm.StatName;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.command.completer.BoosterNameCompleter;
import dev.matswuuu.beeswarm.booster.command.completer.BoosterTypeCompleter;
import dev.matswuuu.beeswarm.booster.BoosterService;
import dev.matswuuu.beeswarm.stat.StatNameCompleter;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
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
                permissions = BoosterCommand.PERMISSION + ".start"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterStartCommand {

    BoosterService boosterService;

    @CommandHandler
    public void execute(@Sender User gamePlayer,
                        @Completer(BoosterNameCompleter.class) String boosterName,
                        @Completer(BoosterTypeCompleter.class) Booster.Type boosterType,
                        Duration boosterDuration,
                        @Completer(StatNameCompleter.class) String buff,
                        float value,
                        @DefaultValue UUID buyer,
                        @DefaultValue String localizedName,
                        @DefaultValue String emoji,
                        @DefaultValue String description) {
        var booster = Booster.builder()
                .name(boosterName)
                .type(boosterType)
                .buyer(buyer == null ? gamePlayer.getId() : buyer)
                .endTime(boosterDuration.toMillis())
                .buff(buff)
                .value(value)
                .localizedName(localizedName.replace("_", " "))
                .emoji(emoji)
                .description(description.replace("_", " "))
                .build();
        boosterService.startBooster(gamePlayer, booster);
    }

}
