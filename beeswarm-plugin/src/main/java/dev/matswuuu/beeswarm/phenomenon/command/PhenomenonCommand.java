package dev.matswuuu.beeswarm.phenomenon.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "phenomenon",
        permissions = "beeswarm.phenomenon",
        executable = false
)
@Component
public class PhenomenonCommand {
}
