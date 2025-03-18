package dev.matswuuu.beeswarm.mod.screen.slot;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum BeeRarity {
    COMMON(30, Palette.GREY, Palette.BLACK),
    RARE(35, Palette.GREY_LIGHT, Palette.GREY, Palette.GREY_MIDDLE, Palette.GREY_DARK),
    EPIC(40, Palette.YELLOW_LIGHT, Palette.YELLOW, Palette.YELLOW_MIDDLE, Palette.YELLOW_DARK),
    LEGENDARY(50, Palette.CYAN_LIGHT, Palette.CYAN, Palette.CYAN_MIDDLE, Palette.CYAN_DARK),
    EVENT(60, Palette.GREEN_LIGHT, Palette.GREEN, Palette.GREEN_MIDDLE, Palette.GREEN_DARK),
    SECRET(80, Palette.BLUE_LIGHT, Palette.BLUE, Palette.BLUE_MIDDLE, Palette.BLUE_DARK),
    NONE(30, Palette.PURPLE_LIGHT, Palette.PURPLE, Palette.PURPLE_MIDDLE, Palette.PURPLE_DARK);

    int particles;
    Color[] colors;

    BeeRarity(int particles, Color... colors) {
        this.particles = particles;
        this.colors = colors;
    }

    public String getLocalizedName() {
        return String.format(I18NPattern.BEE_RARITY_LOCALIZED_NAME_PATTERN, name().toLowerCase());
    }

}
