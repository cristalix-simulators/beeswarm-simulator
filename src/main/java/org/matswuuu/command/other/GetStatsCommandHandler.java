package org.matswuuu.command.other;

import dev.matswuuu.command.CommandData;
import dev.matswuuu.command.handler.PlayerCommandHandler;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.matswuuu.guide.GuideService;
import org.matswuuu.user.UserService;
import org.matswuuu.utils.AdvancedModTransfer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

@Component
@ConfigurationProperties("command.other.getstats")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class GetStatsCommandHandler implements PlayerCommandHandler {

    UserService userService;

    @NonFinal
    CommandData command;

    @Override
    public boolean executeCommand(Player sender, String[] args) {
        var target = userService.getUser(Bukkit.getPlayerExact(args[0]));
        var builder = new StringBuilder();
        for (var e : target.getStats().entrySet())
            builder.append(I18n.of(e.getKey().getName(), e.getValue() * 100)).append("\n");

        new AdvancedModTransfer()
                .writeString(builder.toString())
                .send("bss:stats", sender);

        return true;
    }

}
