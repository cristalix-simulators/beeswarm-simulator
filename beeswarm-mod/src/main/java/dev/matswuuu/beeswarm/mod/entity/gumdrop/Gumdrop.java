package dev.matswuuu.beeswarm.mod.entity.gumdrop;

import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.mod.entity.Moving;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.checkerframework.checker.units.qual.A;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.AbstractElement;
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
        val y = location.getY() - playerY;

        Animation.play(
                new Container(),
                "fall",
                RandomUtils.nextDouble(0.7, 1.8),
                EasingFunc.EASE_IN_CUBIC,
                (__, progress) -> entity.teleport(location.getX(), playerY + y * (1 - progress), location.getZ())
        ).onComplete(__ -> new EntityDieEvent<>(this).call());
    }

}
