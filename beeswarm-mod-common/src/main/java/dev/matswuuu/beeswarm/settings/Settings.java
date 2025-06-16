package dev.matswuuu.beeswarm.settings;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.experimental.UtilityClass;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class Settings {

    public final Map<Class<? extends JsonElement>, Integer> TYPES = new HashMap<>();

    public final String HIDE_PLAYERS = "hide-players";
    public final String HIDE_AMULETS = "hide-amulets";
    public final String HIDE_BEES = "hide-bees";
    public final String SHOW_FULL_NUMBERS = "show-full-numbers";
    public final String SHOW_BEES_LEVEL = "show-bees-level";
    public final String MERGE_CHATS = "merge-chats";
    public final String HIDE_ADVICES = "hide-advices";

    public final String ENABLE_CURSOR_MESSAGE = "enable-cursor-message";
    public final String ENABLE_REWARD_SCREEN = "enable-reward-screen";
    public final String ENABLE_POLLEN_TEXT = "enable-pollen-text";
    public final String ENABLE_MOB_DAMAGE_TEXT = "enable-mob-damage-text";
    public final String ENABLE_TOKEN_COLLECT_ANIMATION = "enable-token-collect-animation";
    public final String ENABLE_OPEN_AND_CLOSE_SCREEN_ANIMATIONS = "enable-open-and-close-screen-animations";

    public final String GUMDROPS_PARTICLES = "gumdrops-particles";
    public final String SPRINKLER_PARTICLES = "sprinkler-particles";
    public final String FIELD_BOOST_PARTICLES = "field-boost-particles";
    public final String SEASON_PARTICLES = "season-particles";
    public final String BOMB_PARTICLES = "bomb-particles";

    static {
        TYPES.put(JsonPrimitive.class, 0);
        TYPES.put(JsonArray.class, 1);
    }

    public int getParticlesAmount(int allParticles, int index) {
        val multipliers = CollectionUtils.<Integer, Double>mapOf(
                0, 1D,
                1, 0.4D,
                2, 0D
        );
        return (int) Math.ceil(multipliers.get(index) * allParticles);
    }

    public int getSettingsType(Class<? extends JsonElement> type) {
        return TYPES.get(type);
    }

    public Class<? extends JsonElement> getSettingJson(int type) {
        for (val e : TYPES.entrySet()) {
            if (e.getValue() == type) return e.getKey();
        }

        throw new IllegalArgumentException("Unknown setting type: " + type);
    }

}
