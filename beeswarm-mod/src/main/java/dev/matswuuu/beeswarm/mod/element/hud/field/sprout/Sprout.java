package dev.matswuuu.beeswarm.mod.element.hud.field.sprout;

import dev.matswuuu.beeswarm.mod.element.notice.BlockInfoNotice;
import dev.matswuuu.beeswarm.mod.element.hud.TextInfo;
import dev.matswuuu.beeswarm.mod.element.notice.InfoNotice;
import dev.matswuuu.beeswarm.mod.element.reward.RewardItem;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprout {

    TextInfo textInfo;
    InfoNotice<?> notice;
    String field;
    UUID id;
    int health;
    long timeRemove;

    public static class SproutRewardItem extends RewardItem {

    }

}
