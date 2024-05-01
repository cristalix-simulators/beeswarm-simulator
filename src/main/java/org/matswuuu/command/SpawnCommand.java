package org.matswuuu.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SpawnCommand extends AbstractCommand {

    WorldsManager worldsManager;

    @Inject
    public SpawnCommand(CommandHandler handler, WorldsManager worldsManager) {
        super("spawn", 5, TimeUnit.SECONDS, handler);
        this.usageMessage += "<world>";
        this.worldsManager = worldsManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        User user = player.getBungeePlayer();
        val worldName = args.length == 0 ? "start" : args[0];
        val world = worldsManager.getWorld(worldName);
        val amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        if (amount >= world.getBeesRequired())
            worldsManager.teleportToSpawn(player, worldName);

        return false;
    }
}
