package dev.matswuuu.beeswarm.mod.data.entity.item;

import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.util.Location;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.AnimationClip;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.Container;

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

        val element = new Container();
        Animation.play(element, "fall", RandomUtils.nextDouble(0.7, 1.8), EasingFunc.EASE_IN_CUBIC, (__, progress) -> {
//            if (location.getY() == playerY) Animation.stop(element, "fall");
            setLocation(location.setY(playerY + distanceY * (1 - progress)));
        }).onStop(__ -> new EntityDieEvent<>(this).call());
    }

}
