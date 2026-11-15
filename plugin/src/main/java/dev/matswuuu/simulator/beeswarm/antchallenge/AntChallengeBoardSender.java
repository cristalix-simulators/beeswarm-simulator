package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.message.MessageService;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Feeds the ant challenge board, which floats over the challenge's field for every player taking
 * it: their round, their points, the time left and the pollen the round asks for. The client draws
 * it, see {@link UpdateAntChallengeDataPayload}; this side only sends the state when it changes,
 * and the client counts the time down by itself.
 */
final class AntChallengeBoardSender {

    private final MessageService messageService;
    /**
     * The last state sent, key = player id. Used on the main thread only.
     */
    private final Map<UUID, UpdateAntChallengeDataPayload> sent = new HashMap<>();

    AntChallengeBoardSender(MessageService messageService) {
        this.messageService = messageService;
    }

    void show(Player player, AntChallengeSession session) {
        UpdateAntChallengeDataPayload payload = build(session);
        sent.put(player.getUniqueId(), payload);
        messageService.send(player, UpdateAntChallengeDataPayload.CHANNEL, payload);
    }

    /**
     * Sends the player the state of their try, if it changed since it was last sent.
     */
    void update(Player player, AntChallengeSession session) {
        UpdateAntChallengeDataPayload payload = build(session);
        if (payload.equals(sent.get(player.getUniqueId()))) return;

        sent.put(player.getUniqueId(), payload);
        messageService.send(player, UpdateAntChallengeDataPayload.CHANNEL, payload);
    }

    void hide(Player player) {
        sent.remove(player.getUniqueId());
        messageService.send(player, UpdateAntChallengeDataPayload.CHANNEL, UpdateAntChallengeDataPayload.inactive());
    }

    /**
     * Drops what was sent to a player who is gone, without sending anything.
     */
    void forget(UUID playerId) {
        sent.remove(playerId);
    }

    private static UpdateAntChallengeDataPayload build(AntChallengeSession session) {
        return new UpdateAntChallengeDataPayload(
                true,
                session.getBoardPos().clone(),
                System.currentTimeMillis(),
                session.getEndsAt(),
                session.getRound(),
                session.getPoints(),
                session.getCollected(),
                session.getRequired()
        );
    }

}
