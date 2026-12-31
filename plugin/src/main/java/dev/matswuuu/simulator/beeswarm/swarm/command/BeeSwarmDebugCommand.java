package dev.matswuuu.simulator.beeswarm.swarm.command;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.util.CommandUtils;
import org.bukkit.entity.Player;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;

/**
 * Toggles particles at the server's bee locations, to compare them with the bees the client draws.
 */
public class BeeSwarmDebugCommand extends BukkitCommand {

    private final BeeSwarmService beeSwarmService;

    public BeeSwarmDebugCommand(BeeSwarmService beeSwarmService) {
        super("bee-debug");
        setAliases(CommandUtils.getAllAliases("bee-debug"));
        setPermission("simulator.bee-debug");
        setAllowedExecutors(CommandExecutorType.PLAYER);
        this.beeSwarmService = beeSwarmService;
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        Player player = execution.getSender().getPlayer();
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();

        beeSwarmService.getSwarm(simulatorPlayer).ifPresentOrElse(swarm -> {
            swarm.setDebug(!swarm.isDebug());
            execution.getSender().sendMessage(swarm.isDebug()
                    ? "Showing server-side bee locations"
                    : "Hiding server-side bee locations");
        }, () -> execution.getSender().sendMessage("Your bee swarm is not loaded yet"));
    }

}
