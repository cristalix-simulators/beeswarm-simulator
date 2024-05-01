package org.matswuuu.hive.slot.screen;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.Palette;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum BeeRarity {
    COMMON("§8", 20, Palette.WORLD_GREY),
    RARE("§7", 35, Palette.GREY_LIGHT, Palette.GREY, Palette.GREY_MIDDLE, Palette.GREY_DARK),
    EPIC("§6", 40, Palette.YELLOW_LIGHT, Palette.YELLOW, Palette.YELLOW_MIDDLE, Palette.YELLOW_DARK),
    LEGENDARY("§b", 50, Palette.CYAN_LIGHT, Palette.CYAN, Palette.CYAN_MIDDLE, Palette.CYAN_DARK),
    EVENT("§a", 60, Palette.GREEN_LIGHT, Palette.GREEN, Palette.GREEN_MIDDLE, Palette.GREEN_DARK),
    NONE("§8", 30, Palette.PURPLE_LIGHT, Palette.PURPLE, Palette.PURPLE_MIDDLE, Palette.PURPLE_DARK),;

    String textColor;
    int particles;
    Palette[] colors;

    BeeRarity(String textColor, int particles, Palette... colors) {
        this.textColor = textColor;
        this.particles = particles;
        this.colors = colors;
    }
}
