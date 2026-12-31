package dev.matswuuu.simulator.beeswarm.antchallenge.listener;

import dev.matswuuu.simulator.beeswarm.antchallenge.AntChallengeService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Starts a try at the ant challenge for a player who interacts with an NPC that has the
 * {@value #METADATA_KEY} metadata flag set on the map.
 */
public class PlayerFlexibleNpcInteractAntChallengeListener implements Listener {

    public static final String METADATA_KEY = "ant-challenge";

    private final AntChallengeService antChallengeService;

    public PlayerFlexibleNpcInteractAntChallengeListener(AntChallengeService antChallengeService) {
        this.antChallengeService = antChallengeService;
    }

    @EventHandler
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (!event.getNpc().getBoolean(METADATA_KEY)) return;

        BeeSwarmPlayer simulatorPlayer = event.getPlayer().getBungeePlayer();
        if (simulatorPlayer == null) return;

        antChallengeService.start(simulatorPlayer);
    }

}
