package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.WorldContext;

/**
 * Shows the {@link AntChallengeBoard} over the challenge's field while the player takes the ant
 * challenge, and feeds it the {@link UpdateAntChallengeDataPayload} the server sends.
 */
public class AntChallengeManager implements Bean {

    @Override
    public void init() {
        AntChallengeBoard board = new AntChallengeBoard();

        // Payloads may arrive off the main thread, which owns the elements.
        MessageService.registerListener(
                UpdateAntChallengeDataPayload.class, UpdateAntChallengeDataPayload.CHANNEL,
                payload -> Enginex.getMinecraft().execute(() -> board.apply(payload))
        );

        // init() runs on the mod's background load thread, and the world context is main-thread owned.
        Enginex.getMinecraft().execute(() -> WorldContext.add(board));
    }

}
