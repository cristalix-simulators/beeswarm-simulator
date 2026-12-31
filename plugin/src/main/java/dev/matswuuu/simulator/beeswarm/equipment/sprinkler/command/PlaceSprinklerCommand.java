package dev.matswuuu.simulator.beeswarm.equipment.sprinkler.command;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.SprinklerService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.util.CommandUtils;
import org.bukkit.entity.Player;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;

/**
 * Places the sender's equipped sprinkler where they stand. The mod sends it on the place sprinkler
 * bind.
 */
public class PlaceSprinklerCommand extends BukkitCommand {

    private final SprinklerService sprinklerService;

    public PlaceSprinklerCommand(SprinklerService sprinklerService) {
        super("place-sprinkler");
        setAliases(CommandUtils.getAllAliases("place-sprinkler"));
        setAllowedExecutors(CommandExecutorType.PLAYER);
        this.sprinklerService = sprinklerService;
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        Player player = execution.getSender().getPlayer();
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();

        if (simulatorPlayer.getEquipment(EquipmentType.SPRINKLER).isEmpty()) {
            NotificationService.fail(simulatorPlayer, "§cУ вас не надета поливалка");
            return;
        }

        if (!sprinklerService.placeSprinkler(simulatorPlayer, player.getLocation())) {
            NotificationService.fail(simulatorPlayer, "§cПоливалку можно поставить только на поле");
        }
    }

}
