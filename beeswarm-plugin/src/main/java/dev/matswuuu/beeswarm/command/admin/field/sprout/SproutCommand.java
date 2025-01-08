package dev.matswuuu.beeswarm.command.admin.field.sprout;

import dev.matswuuu.sprukkit.library.command.annotations.Command;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Command(
        aliases = "sprout",
        permissions = SproutCommand.PERMISSION,
        executable = false
)
@Component
public class SproutCommand {

    public static final String PERMISSION = "beeswarm.command.admin.sprout";

}
