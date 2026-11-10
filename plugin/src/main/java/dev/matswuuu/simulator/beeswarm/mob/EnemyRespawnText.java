package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.VisualViewer;
import dev.matswuuu.simulator.visual.WorldVisualObject;
import org.bukkit.Location;

/**
 * The respawn countdown of a mob, drawn by the client over the mob's spawn point. One countdown is
 * shared by every player; each viewer sees the time left on their own copy of the mob, and the
 * client hides it while there is none.
 */
public class EnemyRespawnText extends WorldVisualObject {

    private final String mobId;
    private final String displayName;
    private final int level;

    public EnemyRespawnText(Location location, String mobId, String displayName, int level) {
        super(location);
        this.mobId = mobId;
        this.displayName = displayName;
        this.level = level;
    }

    /**
     * Sends the time left rather than the respawn time, so the countdown does not depend on the
     * client's clock.
     */
    @Override
    public VisualObjectData serialize(VisualViewer visualViewer) {
        long respawnAt = visualViewer instanceof BeeSwarmPlayer simulatorPlayer
                ? simulatorPlayer.getMob(mobId).map(Mob::getRespawnAt).orElse(0L)
                : 0;

        EnemyRespawnTextData data = new EnemyRespawnTextData();
        data.setId(getId());
        data.setPos(MessageUtils.toArray(location));
        data.setDisplayName(displayName);
        data.setLevel(level);
        data.setMillisLeft(Math.max(0, respawnAt - System.currentTimeMillis()));
        return data;
    }

}
