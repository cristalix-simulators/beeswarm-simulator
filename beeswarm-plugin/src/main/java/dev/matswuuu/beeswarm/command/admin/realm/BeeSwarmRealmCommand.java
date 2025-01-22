package dev.matswuuu.beeswarm.command.admin.realm;


import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.queue.Constants;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;

import java.util.List;
import java.util.Map;

@Command(
        aliases = "bss-realm",
        permissions = "beeswarm.moderation.realm"
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmRealmCommand {

    ITransferService transferService;

    @CommandHandler
    public void execute(@Sender Player sender, int id) {
        var metadata = Map.of(Constants.TARGET_REALM_KEY, RealmId.of("BSS", 1).getRealmName());
        transferService.transfer(sender.getUniqueId(), RealmId.of("BSSQ", 1), metadata);
        log.info("{} moved to {}", sender.getName(), id);
    }

}