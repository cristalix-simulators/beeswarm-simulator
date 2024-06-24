package org.matswuuu.command.other;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.world.WorldService;
import org.matswuuu.user.User;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class WorldCommand extends AbstractCommand {

    WorldService worldService;

    @Inject
    public WorldCommand(CommandHandler handler, WorldService worldService) {
        super("world", 5, TimeUnit.SECONDS, handler);
        this.usageMessage += "<world>";
        this.worldService = worldService;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        User user = player.getBungeePlayer();
        val worldName = args.length == 0 ? "start" : args[0];
        val world = worldService.getWorldData(worldName);
        val amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        if (amount >= world.getBeesRequired())
            worldService.teleportToSpawn(player, worldName);

        return false;
    }

}
