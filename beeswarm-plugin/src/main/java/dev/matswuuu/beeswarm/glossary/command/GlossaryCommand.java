package dev.matswuuu.beeswarm.glossary.command;

import dev.matswuuu.beeswarm.glossary.GlossaryMenu;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Command(
        aliases = "glossary"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlossaryCommand {

    GlossaryMenu glossaryMenu;

    @Cooldown(value = 1, id = "open-glossary", timeUnit = TimeUnit.SECONDS)
    @CommandHandler
    public void execute(@Sender Player player) {
        glossaryMenu.open(player);
    }

}
