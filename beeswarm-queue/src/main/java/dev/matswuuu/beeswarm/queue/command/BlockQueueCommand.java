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

@Command(aliases = "block-queue")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BlockQueueCommand {

    TransferManager transferManager;

    @CommandHandler
    public void execute(@Sender TerminalConsoleCommandSender sender,
                        boolean blocked) {
        transferManager.setQueueBlocked(blocked);
    }

}
