package dev.matswuuu.beeswarm.mod;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@AllArgsConstructor
public class SliderColor {
    
    public static final Map<String, SliderColor> COLOR_MAP = new LinkedHashMap<>();

    public static final SliderColor BLUE = createColor("BLUE", Palette.BLUE, Palette.BLUE_62, Palette.BLUE_LIGHT_62, Palette.BLUE_DARK, Palette.BLUE_DARK_62, Palette.BLUE_62);
    public static final SliderColor RED = createColor("RED", Palette.RED, Palette.RED_62, Palette.RED_LIGHT_62, Palette.RED_MIDDLE, Palette.RED_MIDDLE_62, Palette.RED_62);
    public static final SliderColor YELLOW = createColor("YELLOW", Palette.YELLOW, Palette.YELLOW_62, Palette.YELLOW_LIGHT_62, Palette.YELLOW_MIDDLE, Palette.YELLOW_MIDDLE_62, Palette.YELLOW_62);
    public static final SliderColor GREEN = createColor("GREEN", Palette.GREEN, Palette.GREEN_62, Palette.GREEN_LIGHT_62, Palette.GREEN_MIDDLE, Palette.GREEN_MIDDLE_62, Palette.GREEN_62);
    public static final SliderColor ORANGE = createColor("ORANGE", Palette.ORANGE, Palette.ORANGE_62, Palette.ORANGE_LIGHT_62, Palette.ORANGE_MIDDLE, Palette.ORANGE_MIDDLE_62, Palette.ORANGE_62);
    public static final SliderColor PURPLE = createColor("PURPLE", Palette.PURPLE, Palette.PURPLE_62, Palette.PURPLE_LIGHT_62, Palette.PURPLE_MIDDLE, Palette.PURPLE_MIDDLE_62, Palette.PURPLE_62);
    public static final SliderColor PINK = createColor("PINK", Palette.PINK, Palette.PINK_62, Palette.PINK_LIGHT_62, Palette.PINK_MIDDLE, Palette.PINK_MIDDLE_62, Palette.PINK_62);
    public static final SliderColor CYAN = createColor("CYAN", Palette.CYAN, Palette.CYAN_62, Palette.CYAN_LIGHT_62, Palette.CYAN_MIDDLE, Palette.CYAN_MIDDLE_62, Palette.CYAN_62);
    public static final SliderColor GREY = createColor("GREY", Palette.GREY, Palette.GREY_62, Palette.GREY_LIGHT_62, Palette.GREY_MIDDLE, Palette.GREY_MIDDLE_62, Palette.GREY_62);

    private final Color handleColor;
    private final Color lineColor;
    private final Color stepColor;
    private final Color handleDisableColor;
    private final Color lineDisableColor;
    private final Color stepDisableColor;

    public static SliderColor createColor(String name,
                                          Color handleColor, Color lineColor, Color stepColor,
                                          Color handleDisableColor, Color lineDisableColor, Color stepDisableColor) {
        SliderColor sliderColor = new SliderColor(
                handleColor, lineColor, stepColor,
                handleDisableColor, lineDisableColor, stepDisableColor
        );
        COLOR_MAP.put(name, sliderColor);
        return sliderColor;
    }

    public static SliderColor valueOf(String name) {
        return COLOR_MAP.get(name);
    }

}