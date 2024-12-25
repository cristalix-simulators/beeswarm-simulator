package dev.matswuuu.beeswarm.mod.element.hud.field.sprout;

import dev.matswuuu.beeswarm.mod.element.hud.TextInfo;
import dev.matswuuu.beeswarm.mod.element.reward.RewardItem;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.AbstractCarvedRectangle;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprout {

    TextInfo textInfo;
    String field;
    UUID id;
    int health;
    long timeRemove;

    public static class SproutRewardItem extends RewardItem {

    }

}
