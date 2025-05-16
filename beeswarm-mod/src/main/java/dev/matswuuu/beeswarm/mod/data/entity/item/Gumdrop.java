package dev.matswuuu.beeswarm.mod.data.entity.item;

import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.AnimationClip;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.Container;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Gumdrop extends AbstractArmorStandEntity<Gumdrop> {

    double scale;

    @Override
    public void create() {
        super.create();
        setScale(scale);

        val playerY = Enginex.getPlayer().getY() - 2;
        val distanceY = location.getY() - playerY;

        val clip = new AnimationClip<>(
                new Container(),
                "fall",
                RandomUtils.nextDouble(0.7, 1.8),
                EasingFunc.EASE_IN_CUBIC,
                (e, progress) -> {
                    if (location.getY() == playerY) Animation.stop(e, "fall");
                    setLocation(location.setY(playerY + distanceY * (1 - progress)));
                }
        );
        clip.onStop(__ -> new EntityDieEvent<>(this).call());

        Animation.play(clip);
    }

}
