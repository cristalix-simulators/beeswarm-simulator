package org.matswuuu.command.screen;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.user.User;
import org.matswuuu.user.badge.BadgeManager;

import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OpenBadgeScreenCommand extends AbstractCommand {

    BadgeManager badgeManager;

    @Inject
    public OpenBadgeScreenCommand(CommandHandler handler, BadgeManager badgeManager) {
        super("badges", 3, TimeUnit.SECONDS, handler);
        this.usageMessage += "<loaded>";
        this.badgeManager = badgeManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        User user = player.getBungeePlayer();
        val loaded = args.length != 0 && Boolean.parseBoolean(args[0]);

        if (loaded)
            badgeManager.updateBadges(user);
        else
            badgeManager.sendBadges(user);

        return false;
    }

}
