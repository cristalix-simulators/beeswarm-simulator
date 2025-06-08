package dev.matswuuu.beeswarm.mod.settings.option;

import com.google.gson.JsonElement;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import gg.cristalix.enginex.element.AbstractElement;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public abstract class SettingsOption {

    public static final String HIDE_PLAYERS = "hide-players";
    public static final String HIDE_AMULETS = "hide-amulets";
    public static final String HIDE_BEES = "hide-bees";
    public static final String SHOW_FULL_NUMBERS = "show-full-numbers";
    public static final String SHOW_BEES_LEVEL = "show-bees-level";
    public static final String MERGE_CHATS = "merge-chats";

    public static final String ENABLE_CURSOR_MESSAGE = "enable-cursor-message";
    public static final String ENABLE_REWARD_SCREEN = "enable-reward-screen";
    public static final String ENABLE_POLLEN_TEXT = "enable-pollen-text";
    public static final String ENABLE_MOB_DAMAGE_TEXT = "enable-mob-damage-text";
    public static final String ENABLE_TOKEN_COLLECT_ANIMATION = "enable-token-collect-animation";
    public static final String ENABLE_OPEN_AND_CLOSE_SCREEN_ANIMATIONS = "enable-open-and-close-screen-animations";

    public static final String GUMDROPS_PARTICLES = "gumdrops-particles";
    public static final String SPRINKLER_PARTICLES = "sprinkler-particles";
    public static final String FIELD_BOOST_PARTICLES = "field-boost-particles";
    public static final String SEASON_PARTICLES = "season-particles";
    public static final String BOMB_PARTICLES = "bomb-particles";

    String name;

    public static int getParticlesAmount(int allParticles, int index) {
        val multipliers = CollectionUtils.<Integer, Double>mapOf(
                0, 1D,
                1, 0.4D,
                2, 0D
        );
        return (int) Math.ceil(multipliers.get(index) * allParticles);
    }

    abstract public AbstractElement<?> getElement();

    abstract public JsonElement getValue();

    abstract public void setValue(JsonElement value);

}
