package dev.matswuuu.beeswarm;

import lombok.experimental.UtilityClass;

import java.util.function.Function;

@UtilityClass
public class I18NPattern {

    public final String DATA_NAME = "beeswarm.data.%s.name";

    public final String ITEM_LOCALIZED_NAME_PATTERN = "beeswarm.item.%s.localized-name";
    public final String ITEM_DESCRIPTION_PATTERN = "beeswarm.item.%s.description";
    public final String ITEM_TYPE_TITLE_PATTERN = "beeswarm.item.type.%s.title";
    public final String ITEM_TYPE_DESCRIPTION_PATTERN = "beeswarm.item.type.%s.description";

    public final String MODIFIER_COLOR = "beeswarm.item.modifier.color.%s";
    public final String MODIFIER_TYPE = "beeswarm.item.modifier.type.%s";
    public final String MODIFIER_RARITY = "beeswarm.item.modifier.rarity.%s";

    public final String AMULET_LEVEL_LOCALIZED_NAME = "beeswarm.amulet.%s.level-localized-name";
    public final String AMULET_TYPE_LOCALIZED_NAME = "beeswarm.amulet.type.%s";

    public final String PASSIVE_NAME = "beeswarm.passive.%s.localized-name";
    public final String PASSIVE_DESCRIPTION = "beeswarm.passive.%s.description";

    public final String BEE_ICON_TEXTURE_PATTERN = "%s_icon";
    public final String BEE_ITEM_TEXTURE_PATTERN = "https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/textures/entity/bee/%s_bee.png";
    public final String BEE_LOCALIZED_NAME_PATTERN = "beeswarm.bee.type.%s.localized-name";
    public final String BEE_RARITY_LOCALIZED_NAME_PATTERN = "beeswarm.bee.rarity.%s.localized-name";
    public final String BEE_COLOR_LOCALIZED_NAME_PATTERN = "beeswarm.bee.color.%s.localized-name";
    public final String BEE_ABILITY_LOCALIZED_NAME_PATTERN = "beeswarm.bee.ability.%s.localized-name";
    public final String BEE_ABILITY_DESCRIPTION_PATTERN = "beeswarm.bee.ability.%s.description";

    public final String FIELD_LOCALIZED_NAME_PATTERN = "beeswarm.field.%s.localizedname";
    public final String PREPOSITIONAL_FIELD_LOCALIZED_NAME_PATTERN = "beeswarm.field.%s.case.prepositional";

    public final String WORLD_TEXT_PATTERN = "beeswarm.world-text.%s.text";

    public final String STAT_LOCALIZED_NAME_PATTERN = "beeswarm.user.stats.%s";

    public final String SPROUT_LOCALIZED_NAME_PATTERN = "beeswarm.sprout.%s.localized-name";
    public final String SPROUT_GENITIVE_PATTERN = "beeswarm.sprout.%s.genitive";

    public final String QUEST_TEMPLATE_PATTERN = "beeswarm.quest.requirement.%s.template";
    public final String QUEST_LOCALIZED_NAME_PATTERN = "beeswarm.quest.giver.%s.localized-name";
    public final String QUEST_GENITIVE_PATTERN = "beeswarm.quest.giver.%s.genitive";
    public final String QUEST_START_PATTERN = "beeswarm.quest.giver.%s.start";
    public final String QUEST_DURING_PATTERN = "beeswarm.quest.giver.%s.during";

    public final String BADGE_RANK_TEMPLATE_PATTERN = "beeswarm.badge.%s";
    public final String BADGE_LOCALIZED_NAME_PATTERN = "beeswarm.badges.%s.localized-name";

    public final String CERTAIN_EGG_NAME_PATTERN = "certain-egg-%s";

    public final String STRUCTURE_NPC_NAME_PATTERN = "beeswarm.npc.%s-npc.localized-name";
    public final String STRUCTURE_LOCALIZED_NAME_PATTERN = "beeswarm.structure.%s.localized-name";
    public final String STRUCTURE_INFORMATION_PATTERN = "beeswarm.structure.%s.information";

    public final String MOD_SETTINGS_NAME_PATTERN = "beeswarm.mod-settings.options.%s.localized-name";
    public final String MOD_SETTINGS_DESCRIPTION_PATTERN = "beeswarm.mod-settings.options.%s.description";

    public final String CURSOR_HONEY_PATTERN = "§6+ §r\uE32B §6num(%s)";
    public final String CURSOR_POLLEN_PATTERN = "§6+ §r\uE3C7 §6num(%s)";

    public final String BOOSTER_LOCALIZED_NAME_PATTERN = "beeswarm.booster.%s.localized-name";
    public final String BOOSTER_EMOJI_PATTERN = "beeswarm.booster.%s.emoji";
    public final String BOOSTER_DESCRIPTION_PATTERN = "beeswarm.booster.%s.description";
    public final String BOOSTER_REPLY_PATTERN = "beeswarm.booster.reply.%s";

    public final String WORLD_LOCALIZED_NAME_PATTERN = "beeswarm.world.%s.localized-name";
    public final String SHOP_LOCALIZED_NAME = "beeswarm.shop.%s.localized-name";

    public final String MOB_LOCALIZED_NAME_PATTERN = "beeswarm.mob.enemy.%s.localized-name";
    public final String MOB_GENITIVE_PATTERN = "beeswarm.mob.enemy.%s.genitive";

    public final String INVENTORY_ITEM_CATEGORY_PATTERN = "beeswarm.element.screen.inventory.category.%s";
    public final String INVENTORY_CONTROL_PATTERN = "beeswarm.element.screen.inventory.control.%s";

    public final String BATTLE_PASS_PERIOD = "beeswarm.battle-pass.period.%s";
    public final String BATTLE_PASS_TEMPLATE_PATTERN = "beeswarm.quest.requirement.%s.battle-pass";

    public final String PHENOMENON_NAME = "beeswarm.phenomenon.%s.name";
    public final String PHENOMENON_TEXTURE = "beeswarm.phenomenon.%s.texture";
    public final String PHENOMENON_DESCRIPTION = "beeswarm.phenomenon.%s.description";

    // ============ MOD ============
    public final String ADVICE_PATTERN = "beeswarm.notification.advice.%s";

    public final String GLOSSARY_MARK_TOOLTIP_PATTERN = "beeswarm.element.screen.glossary.%s.tooltip";

}
