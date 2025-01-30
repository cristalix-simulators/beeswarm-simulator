package dev.matswuuu.beeswarm.command.admin.field.sprout;

import dev.matswuuu.beeswarm.command.completer.field.FieldTabCompleter;
import dev.matswuuu.beeswarm.command.completer.field.sprout.SproutTabCompleter;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = SproutCommand.class,
        value = @Command(
                aliases = "spawn",
                permissions = SproutSpawnCommand.SPAWN_PERMISSION
        )
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutSpawnCommand {

    public static final String SPAWN_PERMISSION = SproutCommand.PERMISSION + ".spawn";

    FieldService fieldService;
    SproutService sproutService;

    @CommandHandler
    public void spawn(@Sender CommandSender sender,
                      @Completer(FieldTabCompleter.class) String fieldName,
                      @Completer(SproutTabCompleter.class) String sproutName,
                      @DefaultValue double required,
                      @Completer(PlayerCompleterHandler.class) @DefaultValue Player summoner) {
        log.info("{} spawned sprout '{}' on '{}'. Summoner is {}",
                sender.getName(), sproutName, fieldName, summoner);

        sproutService.spawnSprout(
                sproutName,
                GamePlayerUtil.getGamePlayer(summoner),
                fieldService.getField(fieldName),
                required
        );
    }

}
