package dev.matswuuu.beeswarm.quest.command;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.quest.QuestMenu;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(
        aliases = "quests",
        description = "beeswarm.command.open-badge-screen.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenQuestScreenCommand {

    QuestMenu questMenu;

    @Cooldown(value = 1, id = "quest-menu")
    @CommandHandler
    public void execute(@Sender Player player) {
        questMenu.open(player);
    }

}
