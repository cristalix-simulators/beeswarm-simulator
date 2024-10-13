package dev.matswuuu.beeswarm.quest.data;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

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

    DISCOVER_BEE_TYPE(Type.OTHER),
    COLLECT_ABILITY(Type.OTHER),
    MAKE_HONEY(Type.OTHER),
    ADD_BATTLEPOINT(Type.OTHER),
    COMPLETE_QUEST(Type.OTHER),
    PLAYTIME(Type.OTHER),

    RAISE_BEE_LEVEL(Type.OTHER),
    FEED_TREAT_TO_BEE(Type.ITEM),

    KILL_MOB(Type.MOB);

    String template;
    Type type;

    public static final String EMPTY_KEY = "VALUE";

    QuestRequirement(Type type) {
        this.type = type;
        var key = name().toLowerCase().replace("_", "-");
        this.template = I18NPattern.QUEST_TEMPLATE_PATTERN.formatted(key);
    }

    private String getLocalizedName(String object) {
        if (object.equals(EMPTY_KEY)) return object;

        return switch (type) {
            case FIELD, ITEM -> type.getTemplate().formatted(object);
            case MOB -> {
                object = object.contains("%") ?
                        object.substring(0, object.length() - 2) : object;
                yield type.getTemplate().formatted(object);
            }
            case OTHER -> object;
        };
    }

    public String applyTemplate(String key, long value) {
        var localizedName = getLocalizedName(key);
        var formatted = Utils.formatNumber(value);
        var template = this == RAISE_BEE_LEVEL ? this.template + (value == 1 ? 1 : 2) : this.template;
        return I18n.of(template, formatted, localizedName);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    private enum Type {
        FIELD("beeswarm.field.%s.localizedname"),
        ITEM(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN),
        MOB("beeswarm.mob.enemy.%s.localizedname"),
        OTHER(null);

        String template;
    }

}
