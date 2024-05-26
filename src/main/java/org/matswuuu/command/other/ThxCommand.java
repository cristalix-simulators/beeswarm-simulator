package org.matswuuu.command.other;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.invoice.booster.BoosterManager;
import org.matswuuu.user.User;

import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ThxCommand extends AbstractCommand {

    BoosterManager boosterManager;

    @Inject
    public ThxCommand(CommandHandler handler, BoosterManager boosterManager) {
        super("thx", 1, TimeUnit.SECONDS, handler);
        this.boosterManager = boosterManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        User user = player.getBungeePlayer();
        boosterManager.thx(user);

        return false;
    }

}
