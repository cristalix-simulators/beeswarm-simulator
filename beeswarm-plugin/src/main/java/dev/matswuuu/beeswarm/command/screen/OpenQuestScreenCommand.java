package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.beeswarm.quest.BearQuestMenuManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Command(
        aliases = "quests",
        description = "beeswarm.command.open-badge-screen.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OpenQuestScreenCommand {

    BearQuestMenuManager bearQuestMenuManager;

    @Cooldown(value = 3, id = "quests-screen")
    @CommandHandler
    public void execute(@Sender User sender) {
        bearQuestMenuManager.sendQuests(sender);
    }

}
