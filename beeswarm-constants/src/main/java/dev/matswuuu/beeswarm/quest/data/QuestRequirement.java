package dev.matswuuu.beeswarm.quest.data;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum QuestRequirement {
    COLLECT_ANY_POLLEN_FROM_FIELD(Type.FIELD),
    COLLECT_RED_POLLEN_FROM_FIELD(Type.FIELD),
    COLLECT_BLUE_POLLEN_FROM_FIELD(Type.FIELD),
    COLLECT_WHITE_POLLEN_FROM_FIELD(Type.FIELD),
    COLLECT_GOO_FROM_FIELD(Type.FIELD),
    COLLECT_ANY_POLLEN(Type.FIELD),
    COLLECT_RED_POLLEN(Type.FIELD),
    COLLECT_BLUE_POLLEN(Type.FIELD),
    COLLECT_WHITE_POLLEN(Type.FIELD),
    COLLECT_GOO(Type.FIELD),

    DESTROY_SPROUT(Type.OTHER),

    DISCOVER_BEE_TYPE(Type.OTHER),
    COLLECT_ABILITY(Type.ABILITY),

    MAKE_HONEY(Type.OTHER),
    COMPLETE_QUEST(Type.OTHER),

    BUY_ITEM(Type.ITEM),
    USE_ITEM(Type.ITEM),
    CRAFT_ITEM(Type.ITEM),
    EQUIP_ITEM(Type.ITEM),

    LOG_IN(Type.OTHER),
    PLAYTIME(Type.OTHER),

    RAISE_BEE_LEVEL(Type.OTHER),
    FEED_TREAT_TO_BEE(Type.ITEM),

    ADD_BATTLEPOINT(Type.OTHER),
    REACH_ANT_CHALLENGE_SCORE(Type.OTHER),
    KILL_MOB(Type.MOB),
    DEFEAT_BOSS(Type.MOB);

    Type type;

    public static final String EMPTY_KEY = "VALUE";

    public String getQuestTemplate() {
        return String.format(I18NPattern.QUEST_TEMPLATE_PATTERN, name());
    }

    public String getBattlePassTemplate() {
        return String.format(I18NPattern.BATTLE_PASS_TEMPLATE_PATTERN, name());
    }

    public String getLocalizedName(String object) {
        if (object.equals(EMPTY_KEY)) return object;
        switch (type) {
            case FIELD:
            case ITEM:
            case ABILITY:
                return String.format(type.getTemplate(), object);

            case MOB:
                if (object.contains("%")) {
                    object = object.substring(0, object.length() - 2);
                }
                return String.format(type.getTemplate(), object);

            case OTHER:
                return object;

            default:
                throw new IllegalArgumentException("Unknown type: " + type);
        }
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    private enum Type {
        FIELD(I18NPattern.FIELD_LOCALIZED_NAME_PATTERN),
        ITEM(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN),
        MOB(I18NPattern.MOB_LOCALIZED_NAME_PATTERN),
        ABILITY(I18NPattern.BEE_ABILITY_LOCALIZED_NAME_PATTERN),
        OTHER(null);

        String template;
    }

}
