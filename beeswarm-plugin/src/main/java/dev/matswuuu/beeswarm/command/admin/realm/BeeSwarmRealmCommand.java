package dev.matswuuu.beeswarm.command.admin.realm;


import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.annotations.validation.ValidateWith;
import dev.matswuuu.sprukkit.queue.Constants;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;

import java.util.Map;

@Command(
        aliases = "realm",
        permissions = "beeswarm.vip.realm"
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmRealmCommand {

    ITransferService transferService;

    @CommandHandler
    public void execute(@Sender Player sender, int id) {
        var metadata = Map.of(Constants.TARGET_REALM_KEY, RealmId.of("BSS", id).getRealmName());
        transferService.transfer(sender.getUniqueId(), RealmId.of("BSSQ", 1), metadata);
        log.info("{} moved to bss-{}", sender.getName(), id);
    }

}