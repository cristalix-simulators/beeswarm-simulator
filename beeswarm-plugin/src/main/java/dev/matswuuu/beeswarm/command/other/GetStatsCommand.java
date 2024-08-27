package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

@Command(
        aliases = "stats",
        description = "beeswarm.command.stats.description"
)
@Component
public class GetStatsCommand {

    @Cooldown(value = 5, id = "stats")
    @CommandHandler
    public void execute(@Sender Player sender,
                        @PlayerOnline @Completer(PlayerCompleterHandler.class) User target) {
        var builder = new StringBuilder();
        for (var e : target.getStats().entrySet())
            builder.append(I18n.of(e.getKey().getName(), e.getValue() * 100)).append("\n");

        ModTransferManager.get().send(ModTransferChannel.STATS_SCREEN_OPEN, sender, builder.toString());
    }

}
