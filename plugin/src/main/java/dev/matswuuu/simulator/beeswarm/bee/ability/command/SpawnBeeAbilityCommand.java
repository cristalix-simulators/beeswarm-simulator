package dev.matswuuu.simulator.beeswarm.bee.ability.command;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityService;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import dev.matswuuu.simulator.util.CommandUtils;
import org.bukkit.entity.Player;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.IntegerArgument;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Spawns an ability token of one of the sender's bees at the sender's location. The bee is picked by
 * its index in the swarm, from 0, as listed by {@link BeeSwarm#getBees()}: bees ordered by hive slot.
 *
 * <p>The bee's own ability of that name is used if it has one; otherwise the ability is built from
 * its definition, so any configured ability can be tried on any bee.
 */
public class SpawnBeeAbilityCommand extends BukkitCommand {

    private final IntegerArgument indexArgument = new IntegerArgument("index");
    private final StringArgument abilityArgument = new StringArgument("ability");

    private final BeeSwarmService beeSwarmService;
    private final BeeAbilityService beeAbilityService;

    public SpawnBeeAbilityCommand(BeeSwarmService beeSwarmService, BeeAbilityService beeAbilityService) {
        super("bee-ability");
        setAliases(CommandUtils.getAllAliases("bee-ability"));
        setPermission("simulator.bee-ability");
        setAllowedExecutors(CommandExecutorType.PLAYER);
        setArguments(indexArgument, abilityArgument);
        this.beeSwarmService = beeSwarmService;
        this.beeAbilityService = beeAbilityService;
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        Player player = execution.getSender().getPlayer();
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        int index = execution.getArgumentValue(indexArgument);
        String abilityName = execution.getArgumentValue(abilityArgument);

        BeeSwarm swarm = beeSwarmService.getSwarm(simulatorPlayer).orElse(null);
        if (swarm == null) {
            execution.getSender().sendMessage("Your bee swarm is not loaded yet");
            return;
        }

        List<SwarmBeeData> bees = swarm.getBees();
        if (index < 0 || index >= bees.size()) {
            execution.getSender().sendMessage("Bee index must be from 0 to %d".formatted(bees.size() - 1));
            return;
        }

        int slotId = bees.get(index).getSlotId();
        Bee bee = simulatorPlayer.getHiveSlot(slotId).map(HiveSlot::getBee).orElse(null);
        if (bee == null) {
            execution.getSender().sendMessage("No bee at index %d".formatted(index));
            return;
        }

        Optional<BeeAbility> ability = findAbility(bee, abilityName);
        if (ability.isEmpty()) {
            execution.getSender().sendMessage("Unknown bee ability: %s".formatted(abilityName));
            return;
        }

        if (!beeAbilityService.spawnAt(simulatorPlayer, slotId, bee, ability.get(), player.getLocation())) {
            execution.getSender().sendMessage("Bee ability %s has no handler".formatted(abilityName));
            return;
        }
        execution.getSender().sendMessage("Spawned %s of %s at index %d"
                .formatted(abilityName, bee.getName(), index));
    }

    private Optional<BeeAbility> findAbility(Bee bee, String abilityName) {
        for (BeeAbility ability : bee.getAbilities()) {
            if (ability.getName().equals(abilityName)) {
                return Optional.of(ability);
            }
        }

        BeeAbilityProperties properties = new BeeAbilityProperties();
        properties.setName(abilityName);
        properties.setProbability(1);
        properties.setSpawnCooldown(Duration.ZERO);
        return beeAbilityService.getDefinition(abilityName)
                .map(definition -> definition.build(properties));
    }

}
