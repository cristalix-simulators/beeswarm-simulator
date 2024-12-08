package dev.matswuuu.beeswarm.queue.command;

import com.destroystokyo.paper.console.TerminalConsoleCommandSender;
import dev.matswuuu.beeswarm.queue.TransferManager;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.locate.ILocateService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;

@Command(aliases = "transfer")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TransferCommand {

    IRealmService realmService;
    ITransferService transferService;

    @CommandHandler
    public void execute(@Sender TerminalConsoleCommandSender sender,
                        String type, int id) {
        var target = realmService.getCurrentRealmInfo().getRealmId();
        var realmId = RealmId.of(type, id);
        transferService.transferBatch(realmId, target);
    }

}
