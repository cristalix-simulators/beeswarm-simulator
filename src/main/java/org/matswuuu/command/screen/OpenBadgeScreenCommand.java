package org.matswuuu.command.screen;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.user.User;
import org.matswuuu.user.badge.BadgeManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.openbadgescreen")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class OpenBadgeScreenCommand implements CommandListener {

//    BadgeManager badgeManager;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(User sender, boolean loaded) {
//        if (loaded) badgeManager.updateBadges(sender);
//        else badgeManager.sendBadges(sender);

        return true;
    }

}
