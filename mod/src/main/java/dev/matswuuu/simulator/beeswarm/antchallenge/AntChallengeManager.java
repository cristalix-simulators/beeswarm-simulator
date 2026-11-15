package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.Overlay;

/**
 * Shows the {@link AntChallengeScoreboard} while the player takes the ant challenge and feeds it the
 * {@link UpdateAntChallengeDataPayload} the server sends.
 */
public class AntChallengeManager implements Bean {

    @Override
    public void init() {
        AntChallengeScoreboard scoreboard = new AntChallengeScoreboard();

        // Payloads may arrive off the main thread, which owns the elements.
        MessageService.registerListener(
                UpdateAntChallengeDataPayload.class, UpdateAntChallengeDataPayload.CHANNEL,
                payload -> Enginex.getMinecraft().execute(() -> scoreboard.apply(payload))
        );

        // init() runs on the mod's background load thread, and Overlay is main-thread owned.
        Enginex.getMinecraft().execute(() -> Overlay.add(scoreboard));
    }

}
