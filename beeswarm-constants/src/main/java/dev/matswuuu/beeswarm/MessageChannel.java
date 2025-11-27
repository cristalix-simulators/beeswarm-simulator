package dev.matswuuu.beeswarm;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MessageChannel {

    public final String CLIENT_INFO = "mtsw:info";

    public final String TOOL_COOLDOWN_UPDATE = "bss:tool-cooldown";

    public final String SEND_NOTIFICATION = "bss:notify";
    public final String SEND_CURSOR_MESSAGE = "bss:cursor";
    public final String COLLECT_POLLEN_FLOWER_BLOCK = "bss:fb-text";

    public final String OVERLAY_TOP_BAR_UPDATE = "bss:update_overlay";

    public final String USE_ITEMS = "bss:use-items";
    public final String UPDATE_AUTO_ITEM_USE = "bss:upd-auto-iu";

    // Inventory
    public final String INVENTORY_OPEN = "bss:inv-open";
    public final String INVENTORY_UPDATE_ITEM = "bss:inv-upd-item";
    public final String EQUIPMENT_MODAL_OPEN = "bss:open-equipment";
    public final String RESPONSE_EQUIPMENT_MODAL = "bss:r-open-equipment";
    public final String CHANGE_EQUIPMENT = "bss:change-equipment";

    // Modification menu
    public final String OPEN_ITEM_MODIFICATION_SELECTION_MENU = "bss:o-i-m-s-m";
    public final String REQUEST_OPEN_ITEM_MODIFICATION_MENU = "bss:r-o-i-m-m";
    public final String OPEN_ITEM_MODIFICATION_MENU = "bss:o-i-m-m";
    public final String SET_ITEM_MODIFIER = "bss:set-item-mdf";
    public final String ITEM_GUMDROP_SPAWN = "bss:gumdrop-spawn";
    public final String PLACE_SPRINKLER = "bss:add_sprinkler";
    public final String DESTROY_SPRINKLER = "bss:remove_sprinkler";

    // Modifier change menu
    public final String OPEN_MODIFIER_CHANGE_MENU = "bss:o-m-ch-m";
    public final String REQUEST_OPEN_MODIFIER_UPGRADE_MODAL = "bss:romum";
    public final String OPEN_MODIFIER_UPGRADE_MODAL = "bss:omum";
    public final String UPGRADE_ITEM_MODIFIER = "bss:upgrade-modifier";
    public final String CHANGE_MODIFIERS = "bss:change-mdfrs";

    public final String CHANGE_WORLD = "bss:change_world";
    public final String WORLD_MENU_OPEN = "bss:open-world-screen";

    public final String BADGES_MENU_OPEN = "bss:badges-menu-o";

    public final String QUEST_MENU_OPEN = "bss:quest-open";
    public final String QUEST_ADD = "bss:quest-add";
    public final String QUEST_REMOVE = "bss:quest-remove";
    public final String QUEST_UPDATE = "bss:quest-update";

    public final String STATS_REQUEST = "bss:stats-request";
    public final String STATS_RECEIVE = "bss:stats-receive";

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
    public final String HIVE_SLOT_JELLY_MODAL_REQUEST = "bss:jelly-modal-r";
    public final String HIVE_SLOT_JELLY_MODAL_LOAD = "bss:jelly-modal-l";
    public final String HIVE_SLOT_USE_JELLY = "bss:use-jelly";
    public final String HIVE_INFO_SCREEN_OPEN = "bss:hive-info-screen";
    public final String HIVE_INFO_MENU_SHARE = "bss:hive-info-share";
    public final String HIVE_BEE_CREATE = "bss:create_bee";
    public final String HIVE_BEE_TOKEN_SPAWN = "bss:spawn_bee_token";
    public final String HIVE_BEE_ABILITY_ACTIVATE = "bss:bee-ability";
    public final String BEE_UPDATE = "bss:bee-update";
    public final String TOKENS_REMOVE = "bss:tokens-remove";

    public final String TRIANGULATE_ACTIVATE = "bss:triangulate";
    public final String TRIANGULATE_COLLECT = "bss:triangulate-c";
    public final String MARK_ADD = "bss:mark-add";

    public final String GLOSSARY_OPEN_MENU = "bss:g-open";
    public final String GLOSSARY_LOAD_REQUEST = "bss:g-load-req";
    public final String GLOSSARY_LOAD = "bss:g-load";

    public final String AMULET_CHANGE = "bss:amulet-change";
    public final String AMULET_STASH_MENU_OPEN = "bss:amulet-st-oo";
    public final String AMULET_EQUIP = "bss:amulet-equip";
    public final String AMULET_HISTORY_SCREEN_OPEN = "bss:amulet-history";
    public final String AMULET_RESTORE = "bss:amulet-restore";
    public final String AMULET_UPGRADE_SCREEN_UPDATE = "bss:amulet-upgrade-u";
    public final String AMULET_UPGRADE_SCREEN_SWITCH = "bss:amulet-upgrade-s";
    public final String AMULET_UPGRADE = "bss:amulet-upgrade";

    public final String AMULET_REMOVE = "bss:amulet-rmve";
    public final String AMULET_REMOVE_MENU_OPEN = "bss:amulet-rm-oo";

    public final String SHOP_BUY = "bss:shop-buy";
    public final String MULTIPLE_SHOP_OPEN = "bss:m-s-o";
    public final String SINGLE_SHOP_OPEN = "bss:s-s-o";
    public final String TICKET_SHOP_OPEN = "bss:t-s-o";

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
    public final String SPROUT_INFORMATION_UPDATE = "bss:sprout-info-upd";

    public final String REWARD_MENU_OPEN = "bss:reward-screen";
    public final String POSSIBLE_REWARD_MENU_OPEN = "bss:p-r-m-p";

    public final String SETTINGS_SYNC = "bss:settings-sync";
    public final String CHAT_MERGE = "bss:chat-merge";

    public final String REALM_SELECTION_MENU_OPEN = "bss:realm-selection";

    public final String FLAME_SPAWN = "bss:flame-spawn";
    public final String BUBBLE_SPAWN = "bss:bubble-spawn";

    public final String ROGUE_VICIOUS_BEE_SPAWN_SPIKES = "bss:rvb-spikes";

    public final String PHENOMENON_START = "bss:phn-start";
    public final String PHENOMENON_REMOVE = "bss:phn-remove";

    public final String PASSIVE_ABILITY_UPDATE = "bss:psv-update";


}