package dev.matswuuu.beeswarm.quest.command;

import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.completer.TabCompleter;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = QuestCommand.class,
        value = @Command(
                aliases = "complete",
                permissions = "beeswarm.quest.complete"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CompleteQuestCommand {

    QuestService questService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) User target,
                        String questName) {
        var quest = target.getQuests().getCurrentQuest(questName);
        if (quest == null) {
            sender.sendMessage("No quest found with name %s".formatted(questName));
            return;
        }

        var requirements = quest.getRequirements();
        for (var requirement : requirements.keySet()) {
            questService.completeQuest(target, quest, requirement, requirements.get(requirement));
        }
    }

}
