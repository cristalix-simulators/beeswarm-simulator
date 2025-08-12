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
    public final String WORLD_MENU_OPEN = "bss:open-world-screen";

    public final String BADGES_ADD = "bss:add-badges";
    public final String BADGES_UPDATE = "bss:update-badges";

    public final String QUEST_MENU_OPEN = "bss:quest-open";
    public final String QUEST_ADD = "bss:quest-add";
    public final String QUEST_REMOVE = "bss:quest-remove";
    public final String QUEST_UPDATE = "bss:quest-update";

    public final String STATS_LOAD = "bss:stats-load";
    public final String STATS_REQUEST = "bss:stats-request";
    public final String STATS_RECEIVE = "bss:stats-receive";

    public final String EFFECT_ADD = "bss:add-effect";
    public final String EFFECT_REMOVE = "bss:remove-effect";
    public final String EFFECT_UPDATE = "bss:update-effect";
    public final String FIELD_BOOST_ADD = "bss:field_boost_add";
    public final String FIELD_BOOST_REMOVE = "bss:field_boost_rem";

    public final String HIVE_CONVERT = "bss:convert";
    public final String HIVE_SLOT_MENU_OPEN = "bss:slot-menu-open";
    public final String HIVE_SLOTS_LOAD = "bss:slots-load";
    public final String HIVE_SLOT_UPDATE = "bss:update-slot";
    public final String HIVE_SLOT_ITEM_USE = "bss:slot_item_use";
    public final String HIVE_SLOT_FEED_BEE_MODAL_REQUEST = "bss:feed-bee-modal-r";
    public final String HIVE_SLOT_FEED_BEE_MODAL_LOAD = "bss:feed-bee-modal-l";
    public final String HIVE_INFO_SCREEN_OPEN = "bss:hive-info-screen";
    public final String HIVE_INFO_MENU_SHARE = "bss:hive-info-share";
    public final String HIVE_BEE_CREATE = "bss:create_bee";
    public final String HIVE_BEE_TOKEN_SPAWN = "bss:spawn_bee_token";
    public final String HIVE_BEE_ABILITY_ACTIVATE = "bss:bee-ability";
    public final String BEE_UPDATE = "bss:bee-update";

    public final String GLOSSARY_OPEN_MENU = "bss:g-open";
    public final String GLOSSARY_LOAD_REQUEST = "bss:g-load-req";
    public final String GLOSSARY_LOAD = "bss:g-load";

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
    public final String MOB_INFO_UPDATE = "bss:mob-info-update";

    public final String ENTITY_SYNCHRONIZE_TIME = "bss:sync-time";

    public final String BLENDER_OPEN_CHOICE_SCREEN = "bss:blender-ch-open";
    public final String BLENDER_OPEN_CRAFTING_SCREEN = "bss:blender-cr-open";
    public final String BLENDER_CRAFT_ITEM = "bss:blender-craft";
    public final String BLENDER_STOP = "bss:blender-stop";
    public final String BLENDER_SPEED = "bss:blender-speed";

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
    public final String PLAYER_DATA_UPDATE = "bss:player-data-load";
    public final String PLAYER_BINDS_UPDATE = "bss:player-binds-upd";

    public final String SETTINGS_SYNC = "bss:settings-sync";
    public final String CHAT_MERGE = "bss:chat-merge";

    public final String REALM_SELECTION_MENU_OPEN = "bss:realm-selection";

    public final String FLAME_SPAWN = "bss:flame-spawn";
    public final String BUBBLE_SPAWN = "bss:bubble-spawn";

    public final String ROGUE_VICIOUS_BEE_SPAWN_SPIKES = "bss:rvb-spikes";

}