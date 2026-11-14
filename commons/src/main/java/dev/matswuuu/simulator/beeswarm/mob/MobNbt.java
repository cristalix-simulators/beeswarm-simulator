package dev.matswuuu.simulator.beeswarm.mob;

/**
 * Keys of the custom NBT the server writes on a spawned mob entity, which the client reads to draw
 * the mob's health bar. The mob's current health travels in the entity's own health, not here.
 */
public final class MobNbt {

    /**
     * The mob's display name, a string. Only mob entities carry it, so its presence marks one.
     */
    public static final String DISPLAY_NAME = "bssMobName";
    /**
     * The mob's level, an int.
     */
    public static final String LEVEL = "bssMobLevel";
    /**
     * The mob's maximum health, a double. The client cannot read it from the entity: no attributes
     * are sent for a fake entity.
     */
    public static final String MAX_HEALTH = "bssMobMaxHealth";

    private MobNbt() {
    }

}
