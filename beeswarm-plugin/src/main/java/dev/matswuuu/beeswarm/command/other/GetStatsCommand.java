package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.user.UserService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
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

@Component
@ConfigurationProperties("command.other.getstats")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GetStatsCommand implements CommandListener {

    UserService userService;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(Player sender, User target) {
        if (target == null) {
            sender.sendMessage(new TranslatableComponent("beeswarm.command.playeroffline"));
            return true;
        }

        var builder = new StringBuilder();
        for (var e : target.getStats().entrySet())
            builder.append(I18n.of(e.getKey().getName(), e.getValue() * 100)).append("\n");

        new AdvancedModTransfer()
                .writeString(builder.toString())
                .send("bss:stats", sender);

        return true;
    }

}
