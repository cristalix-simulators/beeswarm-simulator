package dev.matswuuu.simulator.beeswarm.i18n;

import dev.matswuuu.simulator.i18n.SimulatorI18n;

/**
 * The single source of all beeswarm simulator localization keys.
 *
 * <p>Localization payloads are built with {@link SimulatorI18n#of(String, Object...)}.</p>
 */
public final class BeeSwarmI18n {

    private BeeSwarmI18n() {
    }

    // Requirement

    public static final String REQUIREMENT_COLLECT_POLLEN = "i18n.simulator.beeswarm.requirement.collect_pollen";
    public static final String REQUIREMENT_COLLECT_POLLEN_COLOR = "i18n.simulator.beeswarm.requirement.collect_pollen_color";
    public static final String REQUIREMENT_COLLECT_POLLEN_FIELD = "i18n.simulator.beeswarm.requirement.collect_pollen_field";
    public static final String REQUIREMENT_COLLECT_POLLEN_COLOR_FIELD = "i18n.simulator.beeswarm.requirement.collect_pollen_color_field";
    public static final String REQUIREMENT_POLLEN_COLOR_RED = "i18n.simulator.beeswarm.requirement.pollen_color.red";
    public static final String REQUIREMENT_POLLEN_COLOR_BLUE = "i18n.simulator.beeswarm.requirement.pollen_color.blue";
    public static final String REQUIREMENT_POLLEN_COLOR_WHITE = "i18n.simulator.beeswarm.requirement.pollen_color.white";
    public static final String REQUIREMENT_MAKE_HONEY = "i18n.simulator.beeswarm.requirement.make_honey";
    public static final String REQUIREMENT_COLLECT_BEE_ABILITY = "i18n.simulator.beeswarm.requirement.collect_bee_ability";
    public static final String REQUIREMENT_COLLECT_BEE_ABILITY_SPECIFIC = "i18n.simulator.beeswarm.requirement.collect_bee_ability_specific";
    public static final String REQUIREMENT_FEED_BEE = "i18n.simulator.beeswarm.requirement.feed_bee";
    public static final String REQUIREMENT_FEED_BEE_TREAT = "i18n.simulator.beeswarm.requirement.feed_bee_treat";
    public static final String REQUIREMENT_KILL_MOB = "i18n.simulator.beeswarm.requirement.kill_mob";
    public static final String REQUIREMENT_KILL_MOB_SPECIFIC = "i18n.simulator.beeswarm.requirement.kill_mob_specific";
    public static final String REQUIREMENT_DESTROY_SPROUT = "i18n.simulator.beeswarm.requirement.destroy_sprout";
    public static final String REQUIREMENT_DESTROY_SPROUT_SPECIFIC = "i18n.simulator.beeswarm.requirement.destroy_sprout_specific";

    // Blender

    public static final String BLENDER_NOTIFICATION_BUSY = "i18n.simulator.beeswarm.blender.notification.busy";
    public static final String BLENDER_NOTIFICATION_RECIPE_NOT_FOUND = "i18n.simulator.beeswarm.blender.notification.recipe_not_found";
    public static final String BLENDER_NOTIFICATION_INVALID_QUANTITY = "i18n.simulator.beeswarm.blender.notification.invalid_quantity";
    /**
     * Args: item display name, quantity.
     */
    public static final String BLENDER_NOTIFICATION_STARTED = "i18n.simulator.beeswarm.blender.notification.started";
    public static final String BLENDER_NOTIFICATION_NOT_CRAFTING = "i18n.simulator.beeswarm.blender.notification.not_crafting";
    public static final String BLENDER_NOTIFICATION_ALREADY_COMPLETE = "i18n.simulator.beeswarm.blender.notification.already_complete";
    public static final String BLENDER_NOTIFICATION_SPEEDUP_UNAVAILABLE = "i18n.simulator.beeswarm.blender.notification.speedup_unavailable";
    public static final String BLENDER_NOTIFICATION_SPED_UP = "i18n.simulator.beeswarm.blender.notification.sped_up";
    public static final String BLENDER_NOTIFICATION_NOTHING_READY = "i18n.simulator.beeswarm.blender.notification.nothing_ready";
    /**
     * Args: item display name, quantity.
     */
    public static final String BLENDER_NOTIFICATION_CLAIMED = "i18n.simulator.beeswarm.blender.notification.claimed";
    /**
     * Args: item display name, cancelled quantity.
     */
    public static final String BLENDER_NOTIFICATION_CANCELLED = "i18n.simulator.beeswarm.blender.notification.cancelled";

    public static final String BLENDER_MENU_TITLE = "i18n.simulator.beeswarm.blender.menu.title";
    public static final String BLENDER_MENU_RECIPES = "i18n.simulator.beeswarm.blender.menu.recipes";
    public static final String BLENDER_MENU_RECIPES_EMPTY = "i18n.simulator.beeswarm.blender.menu.recipes_empty";
    public static final String BLENDER_MENU_INGREDIENTS = "i18n.simulator.beeswarm.blender.menu.ingredients";
    public static final String BLENDER_MENU_SPEEDUP = "i18n.simulator.beeswarm.blender.menu.speedup";
    /**
     * Args: how many items one speedup price finishes.
     */
    public static final String BLENDER_MENU_SPEEDUP_PER = "i18n.simulator.beeswarm.blender.menu.speedup_per";
    public static final String BLENDER_MENU_SPEEDUP_UNAVAILABLE = "i18n.simulator.beeswarm.blender.menu.speedup_unavailable";
    /**
     * Args: formatted duration of one item.
     */
    public static final String BLENDER_MENU_CRAFT_DURATION = "i18n.simulator.beeswarm.blender.menu.craft_duration";
    /**
     * Args: formatted duration of the whole amount.
     */
    public static final String BLENDER_MENU_TOTAL_DURATION = "i18n.simulator.beeswarm.blender.menu.total_duration";
    public static final String BLENDER_MENU_SELECT_RECIPE = "i18n.simulator.beeswarm.blender.menu.select_recipe";
    public static final String BLENDER_MENU_START = "i18n.simulator.beeswarm.blender.menu.start";
    public static final String BLENDER_MENU_BUSY = "i18n.simulator.beeswarm.blender.menu.busy";
    public static final String BLENDER_MENU_INSUFFICIENT_RESOURCES = "i18n.simulator.beeswarm.blender.menu.insufficient_resources";
    public static final String BLENDER_MENU_CURRENT_CRAFT = "i18n.simulator.beeswarm.blender.menu.current_craft";
    public static final String BLENDER_MENU_IDLE = "i18n.simulator.beeswarm.blender.menu.idle";
    /**
     * Args: item display name, finished quantity, total quantity.
     */
    public static final String BLENDER_MENU_CRAFT_PROGRESS = "i18n.simulator.beeswarm.blender.menu.craft_progress";
    public static final String BLENDER_MENU_COMPLETE = "i18n.simulator.beeswarm.blender.menu.complete";
    public static final String BLENDER_MENU_SPEEDUP_PRICE = "i18n.simulator.beeswarm.blender.menu.speedup_price";
    public static final String BLENDER_MENU_SPEEDUP_BUTTON = "i18n.simulator.beeswarm.blender.menu.speedup_button";
    public static final String BLENDER_MENU_CLAIM_BUTTON = "i18n.simulator.beeswarm.blender.menu.claim_button";
    public static final String BLENDER_MENU_CANCEL_BUTTON = "i18n.simulator.beeswarm.blender.menu.cancel_button";
    /**
     * Args: item display name, the speedup price as text.
     */
    public static final String BLENDER_MENU_SPEEDUP_CONFIRM = "i18n.simulator.beeswarm.blender.menu.speedup_confirm";
    /**
     * Args: item display name, how many unfinished items are cancelled.
     */
    public static final String BLENDER_MENU_CANCEL_CONFIRM = "i18n.simulator.beeswarm.blender.menu.cancel_confirm";

    // Vicious bee event

    public static final String VICIOUS_BEE_STATISTICS_DAMAGE_DEALT = "i18n.simulator.beeswarm.event.vicious_bee.statistics.damage_dealt";
    public static final String VICIOUS_BEE_SPAWN_TOAST = "i18n.simulator.beeswarm.event.vicious_bee.spawn_toast";
    public static final String VICIOUS_BEE_DEFEATED_TOAST = "i18n.simulator.beeswarm.event.vicious_bee.defeated_toast";

}
