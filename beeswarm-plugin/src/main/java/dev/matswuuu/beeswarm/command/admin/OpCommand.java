package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.List;

@Command(
        aliases = "op",
        description = "beeswarm.command.op.description",
        permissions = "beeswarm.admin"
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpCommand {

    SchedulerService schedulerService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) @PlayerOnline Player target) {
        var service = IPermissionService.get();
        service.getPermissionContext(target.getUniqueId()).thenAccept(context ->
                schedulerService.runTask(() -> context.setPermissions(List.of("*")))
        );

        sender.sendMessage("Successfully opped!");
        log.info("{} was opped by {}", target.getName(), sender.getName());
    }

}
