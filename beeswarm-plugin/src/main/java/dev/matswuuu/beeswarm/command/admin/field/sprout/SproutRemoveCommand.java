package dev.matswuuu.beeswarm.command.admin.field.sprout;

import dev.matswuuu.beeswarm.command.completer.field.FieldTabCompleter;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = SproutCommand.class,
        value = @Command(
                aliases = "remove",
                permissions = SproutRemoveCommand.REMOVE_PERMISSION
        )
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutRemoveCommand {

    public static final String REMOVE_PERMISSION = SproutCommand.PERMISSION + ".remove";

    FieldService fieldService;
    SproutService sproutService;

    @CommandHandler
    public void spawn(@Sender CommandSender sender,
                      @Completer(FieldTabCompleter.class) String fieldName) {
        log.info("{} removed sprout from '{}'", sender.getName(), fieldName);

        var field = fieldService.getField(fieldName);
        if (field.getSprout() != null) sproutService.removeSprout(field);
    }

}
