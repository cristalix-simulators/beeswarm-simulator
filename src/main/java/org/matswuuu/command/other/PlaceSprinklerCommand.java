package org.matswuuu.command.other;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.item.shopitem.sprinkler.SprinklerService;
import org.matswuuu.user.User;

import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class PlaceSprinklerCommand extends AbstractCommand {

    SprinklerService sprinklerService;

    @Inject
    public PlaceSprinklerCommand(CommandHandler handler, SprinklerService sprinklerService) {
        super("placesprinkler", 5, TimeUnit.SECONDS, handler);
        this.sprinklerService = sprinklerService;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        User user = player.getBungeePlayer();
        sprinklerService.place(user);

        return false;
    }

}
