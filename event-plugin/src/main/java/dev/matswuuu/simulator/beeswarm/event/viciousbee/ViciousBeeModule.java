package dev.matswuuu.simulator.beeswarm.event.viciousbee;

import dev.matswuuu.simulator.beeswarm.event.swarm.EventBeeSwarmService;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.boss.ViciousBeeCombatService;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.boss.ViciousBeeService;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.player.ViciousBeePlayer;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.player.ViciousBeePlayerInitializer;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.spike.SpikeService;
import dev.matswuuu.simulator.beeswarm.text.ScalingTextService;
import dev.matswuuu.simulator.event.ArenaModule;
import dev.matswuuu.simulator.event.EventPlayerMetadata;
import dev.matswuuu.simulator.event.player.EventPlayerInitializer;
import org.bukkit.event.player.PlayerTeleportEvent;
import ru.cristalix.core.event.EventContext;
import tools.jackson.databind.ObjectMapper;

public class ViciousBeeModule extends ArenaModule<ViciousBeeConfigModule, ViciousBeeArena> {

    private EventBeeSwarmService swarmService;
    private ScalingTextService scalingTextService;
    private ViciousBeeService viciousBeeService;
    private ViciousBeeCombatService combatService;

    public ViciousBeeModule(ViciousBeeArena arena,
                            ObjectMapper objectMapper,
                            ViciousBeeConfigModule configModule) {
        super(arena, objectMapper, configModule);
    }

    /**
     * Called from {@code super.preInit()}, before this module's own services exist: the swarm is only
     * looked up once the player's mods load.
     */
    @Override
    protected EventPlayerInitializer<?> getPlayerInitializer() {
        return new ViciousBeePlayerInitializer(
                worldService,
                visualObjectService,
                objectMapper,
                this::initializeSwarm
        );
    }

    private void initializeSwarm(ViciousBeePlayer eventPlayer) {
        EventPlayerMetadata metadata = eventPlayer.getMetadata();
        if (metadata instanceof ViciousBeePlayerMetadata viciousBeeMetadata) {
            swarmService.addSwarm(eventPlayer.getId(), viciousBeeMetadata.getBees());
        }
    }

    @Override
    public void preInit() {
        super.preInit();
        this.swarmService = new EventBeeSwarmService(messageService);
        this.scalingTextService = new ScalingTextService(messageService);
        SpikeService spikeService = new SpikeService(arena, visualObjectService, configModule.getViciousBeeConfig());
        this.viciousBeeService = new ViciousBeeService(arena, worldService, lifecycleService,
                configModule.getViciousBeeConfig(), spikeService, scalingTextService);
        this.combatService = new ViciousBeeCombatService(swarmService, viciousBeeService);
    }

    @Override
    protected void registerEventListeners() {
        super.registerEventListeners();
        EventContext context = arena.getContext();
        context.subscribe(PlayerTeleportEvent.class, event -> swarmService.recall(event.getPlayer().getUniqueId()));
        context.every(EventBeeSwarmService.TICKS_INTERVAL, _ -> swarmService.tick());
        context.every(ViciousBeeService.TICKS_INTERVAL, _ -> viciousBeeService.tick());
        context.every(ViciousBeeCombatService.TICKS_INTERVAL, _ -> combatService.tick());
        context.every(ScalingTextService.TICKS_INTERVAL, _ -> scalingTextService.tick());
    }

    @Override
    public void destroy() {
        super.destroy();
        if (viciousBeeService != null) {
            viciousBeeService.shutdown();
        }
        if (swarmService != null) {
            swarmService.clear();
        }
    }

}
