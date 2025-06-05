package dev.matswuuu.beeswarm.donate.command;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import org.springframework.stereotype.Component;

@Command(
        aliases = "fake",
        permissions = "beeswarm.donate.fake-balance"
)
@Component
public class SetFakeBalanceCommand {

    @CommandHandler
    public void execute(@Sender User gamePlayer, String key, int amount) {
        gamePlayer.getFakeBalance().put(key, amount);
    }

}
