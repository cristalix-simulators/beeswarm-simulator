package dev.matswuuu.beeswarm.quest.command;

import dev.matswuuu.beeswarm.quest.QuestMenu;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(
        aliases = "quest",
        permissions = "beeswarm.quest",
        executable = false
)
@Component
public class QuestCommand {

}
