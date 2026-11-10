package dev.matswuuu.simulator.beeswarm.text;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.util.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Shows a player short-lived texts in the world, seen by that player only, see
 * {@link ScalingTextsPayload}. The texts shown during a tick are sent together with the next
 * {@link #tick()}, so a bomb collecting a whole field sends one message rather than one per flower.
 */
public class ScalingTextService {

    public static final long TICKS_INTERVAL = 10;

    private final MessageService messageService;
    /**
     * key = player id. Used on the main thread only.
     */
    private final Map<UUID, List<ScalingTextData>> pending = new HashMap<>();

    public ScalingTextService(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Shows the text at the location to the player with the next {@link #tick()}.
     */
    public void show(BeeSwarmPlayer simulatorPlayer, Location location, String text) {
        show(simulatorPlayer, location, text, null);
    }

    /**
     * Shows the tagged text at the location to the player with the next {@link #tick()}. The client
     * first removes the texts with the same tag it still shows, see {@link ScalingTextData#getTag()}.
     */
    public void show(BeeSwarmPlayer simulatorPlayer, Location location, String text, String tag) {
        pending.computeIfAbsent(simulatorPlayer.getId(), _ -> new ArrayList<>())
                .add(new ScalingTextData(MessageUtils.toArray(location), text, tag));
    }

    /**
     * Sends every player the texts shown to them since the last tick. The texts of a player who left
     * are dropped.
     */
    public void tick() {
        if (pending.isEmpty()) return;

        pending.forEach((playerId, texts) -> {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                messageService.send(player, ScalingTextsPayload.CHANNEL, new ScalingTextsPayload(texts));
            }
        });
        pending.clear();
    }

}
