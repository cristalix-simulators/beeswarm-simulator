package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.user.UserService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

@Command(
        aliases = "stats",
        description = "beeswarm.command.stats.description"
)
@Component
public class GetStatsCommand {

    @Cooldown(value = 5, id = "thx")
    @CommandHandler
    public void execute(@Sender @Completer(PlayerCompleterHandler.class) Player sender,
                        @PlayerOnline User target) {
        var builder = new StringBuilder();
        for (var e : target.getStats().entrySet())
            builder.append(I18n.of(e.getKey().getName(), e.getValue() * 100)).append("\n");

        ModTransferManager.get().send("bss:stats", sender, builder.toString());
    }

}
