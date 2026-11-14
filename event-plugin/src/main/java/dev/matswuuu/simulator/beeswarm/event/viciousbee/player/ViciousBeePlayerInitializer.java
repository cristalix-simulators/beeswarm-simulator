package dev.matswuuu.simulator.beeswarm.event.viciousbee.player;

import dev.matswuuu.simulator.beeswarm.event.EventSwarmBee;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeePlayerMetadata;
import dev.matswuuu.simulator.event.EventPlayerMetadata;
import dev.matswuuu.simulator.event.player.EventPlayerInitializer;
import dev.matswuuu.simulator.event.world.EventWorldService;
import dev.matswuuu.simulator.visual.VisualObjectService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import ru.cristalix.core.util.ProfileUtil;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Slf4j
public class ViciousBeePlayerInitializer extends EventPlayerInitializer<ViciousBeePlayer> {

    /**
     * The profile property a player moved into an arena that already exists brings their bees in, see
     * {@link #getPlayerMetadata}.
     */
    private static final String BEES_PROPERTY = "bees";
    private static final TypeReference<List<EventSwarmBee>> BEES_TYPE = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper;
    /**
     * Gives the player their swarm once their client can draw it.
     */
    private final Consumer<ViciousBeePlayer> swarmInitializer;

    public ViciousBeePlayerInitializer(EventWorldService worldService,
                                       VisualObjectService visualObjectService,
                                       ObjectMapper objectMapper,
                                       Consumer<ViciousBeePlayer> swarmInitializer) {
        super("BeeSwarm Simulator", worldService, visualObjectService);
        this.objectMapper = objectMapper;
        this.swarmInitializer = swarmInitializer;
    }

    @Override
    public ViciousBeePlayer createPlayer(UUID playerId) {
        return new ViciousBeePlayer(playerId);
    }

    /**
     * The metadata of a player the arena was not created with. A player moved into an arena that
     * already exists brings each field of their metadata as a profile property instead, so their bees
     * are read from there. A player without it, as one who joined without registering on the game
     * server, has no bees.
     */
    @Override
    public EventPlayerMetadata getPlayerMetadata(Player player) {
        ViciousBeePlayerMetadata playerMetadata = new ViciousBeePlayerMetadata();
        playerMetadata.setBaseFrom(player);

        String bees = ProfileUtil.getProperties(player.getPlayerProfile(), BEES_PROPERTY);
        if (bees != null) {
            try {
                playerMetadata.setBees(objectMapper.readValue(bees, BEES_TYPE));
            } catch (JacksonException exception) {
                log.error("Failed to read the bees of a player. playerId={}", player.getUniqueId(), exception);
            }
        }
        return playerMetadata;
    }

    @Override
    public void initializeMods(ViciousBeePlayer eventPlayer) {
        super.initializeMods(eventPlayer);
        swarmInitializer.accept(eventPlayer);
    }

}
