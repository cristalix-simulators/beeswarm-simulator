package dev.matswuuu.simulator.beeswarm.mob.persistent;

import dev.matswuuu.simulator.beeswarm.mob.Mob;
import lombok.Data;

/**
 * The saved health of a mob with {@code saveHealth}.
 */
@Data
public class MobDocument {

    private String id;
    private double health;

    public static MobDocument from(Mob mob) {
        MobDocument document = new MobDocument();
        document.setId(mob.getId());
        document.setHealth(mob.getHealth());
        return document;
    }

    /**
     * A mob with only the id and health set, completed by
     * {@link dev.matswuuu.simulator.beeswarm.mob.MobService#initMobs}.
     */
    public static Mob to(MobDocument document) {
        return Mob.builder()
                .id(document.getId())
                .health(document.getHealth())
                .build();
    }

}
