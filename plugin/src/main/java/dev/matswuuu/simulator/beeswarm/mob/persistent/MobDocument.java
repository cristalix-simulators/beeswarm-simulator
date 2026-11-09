package dev.matswuuu.simulator.beeswarm.mob.persistent;

import dev.matswuuu.simulator.beeswarm.mob.Mob;
import lombok.Data;

/**
 * The saved health of a mob with {@code saveHealth}, and when a killed mob respawns, so leaving
 * and rejoining does not skip its respawn interval.
 */
@Data
public class MobDocument {

    private String id;
    private double health;
    private long respawnAt;

    public static MobDocument from(Mob mob) {
        MobDocument document = new MobDocument();
        document.setId(mob.getId());
        document.setHealth(mob.getHealth());
        document.setRespawnAt(mob.getRespawnAt());
        return document;
    }

    /**
     * A mob with only the id, health and respawn time set, completed by
     * {@link dev.matswuuu.simulator.beeswarm.mob.MobService#initMobs}.
     */
    public static Mob to(MobDocument document) {
        return Mob.builder()
                .id(document.getId())
                .health(document.getHealth())
                .respawnAt(document.getRespawnAt())
                .build();
    }

}
