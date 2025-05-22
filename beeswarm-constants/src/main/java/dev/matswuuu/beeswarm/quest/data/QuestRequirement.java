package dev.matswuuu.beeswarm.quest.data;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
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
    PLAYTIME(Type.OTHER),

    RAISE_BEE_LEVEL(Type.OTHER),
    FEED_TREAT_TO_BEE(Type.ITEM),

    ADD_BATTLEPOINT(Type.OTHER),
    KILL_MOB(Type.MOB),
    DEFEAT_BOSS(Type.MOB);

    String template;
    Type type;

    public static final String EMPTY_KEY = "VALUE";

    QuestRequirement(Type type) {
        this.type = type;
        val key = name().toLowerCase().replace("_", "-");
        this.template = String.format(I18NPattern.QUEST_TEMPLATE_PATTERN, key);
    }

    private String getLocalizedName(String object) {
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

    public String applyTemplate(String key, long value) {
        var localizedName = getLocalizedName(key);
        var template = this == RAISE_BEE_LEVEL ?
                this.template + (value == 1 ? 1 : 2) : this.template;
        return I18n.of(template, value, localizedName);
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
