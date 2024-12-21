package dev.matswuuu.beeswarm.mod.service.hud.field.sprout;

import dev.matswuuu.beeswarm.mod.data.field.Field;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.SproutTextInfo;
import dev.matswuuu.beeswarm.mod.service.field.FieldService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.event.render.RenderTickPre;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.util.math.V3;

import java.util.Optional;
import java.util.stream.Stream;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutHudInfoService implements Manager {

    @AutowiredBean
    FieldService fieldService;

    @NonFinal
    SproutTextInfo current;

    private void handleInfo(SproutTextInfo sprout) {
        if (sprout == null && current != null) {
            SimpleAnimation.playPosition(
                    current,
                    new V3(current.getSize().getX(), 0),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
            current = null;
        } else if (sprout != null && current == null) {
            current = sprout;
            SimpleAnimation.playPosition(
                    current,
                    new V3(-16, 0),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
        }
    }

    @Override
    public void initialize() {
        Enginex.registerEvent(RenderTickPre.class, event -> {
            val playerV3 = EntityUtil.getPlayerV3();
            val v3 = new V3((int) playerV3.getX(), (int) playerV3.getY(), (int) playerV3.getZ());
            val sprout = fieldService.getFields().values().stream()
                    .filter(v -> v.getSprout() != null && v.getArea().contains(v3))
                    .map(Field::getSprout)
                    .findAny()
                    .orElse(null);
            handleInfo(sprout);
        });
    }

}
