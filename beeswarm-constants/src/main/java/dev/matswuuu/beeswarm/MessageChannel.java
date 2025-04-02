package dev.matswuuu.beeswarm;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MessageChannel {

    public final String TOOL_COOLDOWN_UPDATE = "bss:tool-cooldown";

    public final String SEND_NOTIFICATION = "bss:notify";
    public final String SEND_CURSOR_MESSAGE = "bss:cursor";
    public final String COLLECT_POLLEN_FLOWER_BLOCK = "bss:fb-text";

    public final String OVERLAY_TOP_BAR_UPDATE = "bss:update_overlay";

    public final String ITEM_ADD = "bss:add_item";
    public final String ITEMS_ADD = "bss:add_items";
    public final String ITEM_UPDATE = "bss:update_item";
    public final String ITEM_REMOVE = "bss:remove_item";
    public final String ITEM_EQUIPMENT_UPDATE = "bss:item-equipment";
    public final String ITEM_GUMDROP_SPAWN = "bss:gumdrop-spawn";
    public final String ITEM_JELLYBEANS_TOKEN_SPAWN = "bss:jellybeans-token";
    public final String PLACE_SPRINKLER = "bss:add_sprinkler";
    public final String DESTROY_SPRINKLER = "bss:remove_sprinkler";

    public final String CHANGE_WORLD = "bss:change_world";
    public final String WORLDS_LOAD = "bss:load-worlds";
    public final String WORLD_SCREEN_OPEN = "bss:open-world-screen";
    public final String WORLD_SCREEN_UPDATE = "bss:update-worlds";

    public final String BADGES_ADD = "bss:add-badges";
    public final String BADGES_UPDATE = "bss:update-badges";

    public final String QUEST_SCREEN_OPEN = "bss:quests-screen";

    public final String STATS_LOAD = "bss:stats-load";
    public final String STATS_REQUEST = "bss:stats-request";
    public final String STATS_RECEIVE = "bss:stats-receive";

    public final String EFFECT_ADD = "bss:add-effect";
    public final String EFFECT_REMOVE = "bss:remove-effect";
    public final String EFFECT_UPDATE = "bss:update-effect";
    public final String FIELD_BOOST_ADD = "bss:field_boost_add";
    public final String FIELD_BOOST_REMOVE = "bss:field_boost_rem";

    public final String HIVE_CONVERT = "bss:convert";
    public final String HIVE_SLOTS_LOAD = "bss:slots-load";
    public final String HIVE_SLOT_UPDATE = "bss:update-slot";
    public final String HIVE_INFO_SCREEN_OPEN = "bss:hive-info-screen";
    public final String HIVE_SLOT_ITEM_USE = "bss:slot_item_use";
    public final String HIVE_SLOT_FEED_BEE_MODAL_REQUEST = "bss:feed-bee-modal-r";
    public final String HIVE_SLOT_FEED_BEE_MODAL_LOAD = "bss:feed-bee-modal-l";
    public final String HIVE_BEE_CREATE = "bss:create_bee";
    public final String HIVE_BEE_TOKEN_SPAWN = "bss:spawn_bee_token";
    public final String HIVE_BEE_ABILITY_ACTIVATE = "bss:bee-ability";
    public final String BEE_UPDATE = "bss:bee-update";
    public final String BEE_DATA_LOAD = "bss:bee-data-load";

    public final String DONATE_SCREEN_LOAD = "bss:load-donate-screen";
    public final String DONATE_SCREEN_OPEN = "bss:open-donate-screen";
    public final String DONATE_BUY = "bss:donate-buy";

    public final String GLOSSARY_BEE_REQUEST = "bss:g-bee-request";

    public final String AMULET_CONFIRMATION_SCREEN_OPEN = "bss:amulet-conf-open";
    public final String NEW_AMULET_CONFIRM = "bss:amulet-confirm";
    public final String NEW_AMULET_DECLINE = "bss:amulet-decline";
    public final String AMULET_EQUIP = "bss:amulet-equip";
    public final String AMULET_HISTORY_SCREEN_OPEN = "bss:amulet-history";
    public final String AMULET_RESTORE = "bss:amulet-restore";
    public final String AMULET_UPGRADE_SCREEN_UPDATE = "bss:amulet-upgrade-u";
    public final String AMULET_UPGRADE_SCREEN_SWITCH = "bss:amulet-upgrade-s";
    public final String AMULET_UPGRADE = "bss:amulet-upgrade";

    public final String SHOP_BUY = "bss:shop-buy";
    public final String SHOP_UPDATE_ITEM = "bss:shop-update-item";
    public final String LARGE_SHOP_PRE_OPEN = "bss:lshop-pre-open";
    public final String LARGE_SHOP_REQUEST_UPDATE = "bss:lshop-req-upd";
    public final String LARGE_SHOP_UPDATE = "bss:lshop-upd";
    public final String LARGE_SHOP_REQUEST_PREVIEW = "bss:lshop-req-prev";
    public final String LARGE_SHOP_OPEN_PREVIEW = "bss:lshop-open-prev";
    public final String LARGE_SHOP_REQUEST_FULL = "bss:lshop-req-full";
    public final String LARGE_SHOP_OPEN_FULL = "bss:lshop-open-full";
    public final String LARGE_SHOP_REQUEST_UPDATE_ITEM = "bss:lshop-req-upd-i";
    public final String SMALL_SHOP_PRE_OPEN = "bss:sshop-pre-open";
    public final String SMALL_SHOP_REQUEST_LOAD = "bss:sshop-req-load";
    public final String SMALL_SHOP_LOAD = "bss:sshop-load";
    public final String SMALL_SHOP_REQUEST_UPDATE_ITEM = "bss:sshop-req-upd";
    public final String TICKET_SHOP_LOAD = "bss:tshop-load";
    public final String TICKET_SHOP_UPDATE_ITEM = "bss:tshop-upd";

    public final String MOB_DAMAGE = "bss:mob-damage";
    public final String MOB_RESPAWN_TEXTS_LOAD = "bss:respawn-texts-load";
    public final String MOB_RESPAWN_TEXT_UPDATE = "bss:respawn-text-upd";
//    public final String SPAWN_ROGUE_VICIOUS_BEE_CIRCLES = "bss:vicious-circles";

    public final String ENTITY_SYNCHRONIZE_TIME = "bss:sync-time";

    public final String BLENDER_OPEN_CHOICE_SCREEN = "bss:blender-open";
    public final String BLENDER_REQUEST_ITEM = "bss:blender-req-item";
    public final String BLENDER_LOAD_ITEM = "bss:blender-load";

    public final String BLENDER_IS_CHOICE_SCREEN_LOADED = "bss:blender-ch-loaded";
    public final String BLENDER_REQUEST_CHOICE_SCREEN_LOAD = "bss:blender-req-ch";
    public final String BLENDER_CHOICE_SCREEN_LOAD = "bss:blender-load-ch";
    public final String BLENDER_IS_CRAFT_SCREEN_LOADED = "bss:blender-cr-loaded";
    public final String BLENDER_REQUEST_CRAFT_SCREEN_LOAD = "bss:blender-req-cr";
    public final String BLENDER_CRAFT_SCREEN_LOAD = "bss:blender-load-cr";
    public final String BLENDER_CRAFT_START = "bss:blender-start-cr";
    public final String BLENDER_SPEED = "bss:blender-speed";
    public final String BLENDER_END = "bss:blender-cancel";

    public final String ANT_CHALLENGE_ANTS_SPAWN = "bss:ant-chl-ants-spawn";
    public final String ANT_CHALLENGE_START = "bss:ant-chl-start";
    public final String ANT_CHALLENGE_END = "bss:ant-chl-end";
    public final String ANT_CHALLENGE_NEW_ROUND = "bss:ant-chl-new-round";
    public final String ANT_CHALLENGE_DATA_UPDATE = "bss:ant-chl-data-upd";
    public final String ANT_CHALLENGE_LAWNMOWER_PATH = "bss:ant-chl-lawn-path";
    public final String ANT_CHALLENGE_LAWNMOWER_SPAWN = "bss:ant-chl-lawn-spawn";

    public final String HIDE_AREAS_LOAD = "bss:hide-areas";

    public final String FIELDS_LOAD = "bss:field-loads";

    public final String SPROUT_SPAWN = "bss:sprout-spawn";
    public final String SPROUT_REMOVE = "bss:sprout-remove";
    public final String SPROUT_REWARDS_PREVIEW_OPEN = "bss:sprout-r-load";
    public final String SPROUT_INFORMATION_UPDATE = "bss:sprout-info-upd";

    public final String REWARD_SCREEN_OPEN = "bss:reward-screen";

}