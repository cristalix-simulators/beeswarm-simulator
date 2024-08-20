package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.invoice.booster.BoosterManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Command(
        aliases = {"ty", "thx", "thank", "respect"},
        description = "beeswarm.command.thx.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ThxCommand {

    BoosterManager boosterManager;

    @Cooldown(value = 5, id = "thx")
    @CommandHandler
    public void execute(@Sender Player sender) {
        boosterManager.thx(sender);
    }

}
