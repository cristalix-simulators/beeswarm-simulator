package dev.matswuuu.beeswarm.quest.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "quest",
        permissions = "beeswarm.quest",
        executable = false
)
@Component
public class QuestCommand {

}
