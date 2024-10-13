package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.springframework.stereotype.Component;

@Command(
        aliases = "quests",
        description = "beeswarm.command.open-badge-screen.description"
)
@Component
public class OpenQuestScreenCommand {

    @Cooldown(value = 3, id = "quests-screen")
    @CommandHandler
    public void execute(@Sender User sender) {
        ModTransferManager.get().send(ModTransferChannel.QUEST_SCREEN_OPEN, sender,
                sender.getQuests().getCurrentQuests().values());
    }

}
