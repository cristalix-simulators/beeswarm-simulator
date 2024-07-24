package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.beeswarm.badge.BadgeMenuManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.ArgName;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Command(
        aliases = "badges",
        description = "beeswarm.command.open-badge-screen.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OpenBadgeScreenCommand {

    BadgeMenuManager badgeMenuManager;

    @Cooldown(value = 3, id = "badge-screen")
    @CommandHandler
    public void execute(@Sender User sender,
                        @DefaultValue @ArgName("beeswarm.screen.badge.arg.loaded") boolean loaded) {
        if (loaded) badgeMenuManager.updateBadges(sender);
        else badgeMenuManager.sendBadges(sender);
    }

}
