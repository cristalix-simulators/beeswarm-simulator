package dev.matswuuu.beeswarm.mod.service.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.data.field.Field;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import dev.matswuuu.beeswarm.mod.service.element.notice.NoticeService;
import dev.matswuuu.beeswarm.mod.service.field.FieldService;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;
import dev.matswuuu.beeswarm.util.TimeUtil;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.event.lifecycle.GameTickPost;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.math.V3;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutService implements Manager {

    WorldService worldService;
    FieldService fieldService;
    NoticeService noticeService;

    @NonFinal
    Sprout current;

    private void handleInfo(Sprout sprout) {
        if (sprout == null && current != null) {
            val textInfo = current.getTextInfo();
            SimpleAnimation.playPosition(
                    textInfo,
                    new V3(textInfo.getSize().getX(), 0),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
            current = null;
        } else if (sprout != null && current == null) {
            val field = fieldService.getField(sprout.getField());
            if (!field.getWorld().equals(worldService.getWorldName())) return;

            current = sprout;

            val textInfo = current.getTextInfo();
            textInfo.setAlpha(1);
            SimpleAnimation.playPosition(
                    textInfo,
                    new V3(-16, 0),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
        }
    }

    @Override
    public void initialize() {
        Enginex.registerEvent(GameTickPost.class, event -> {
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

    public void addSprout(Sprout sprout) {
        fieldService.getField(sprout.getField()).setSprout(sprout);
        noticeService.addNotice(sprout.getNotice());
        val textInfo = sprout.getTextInfo();
        Overlay.add(textInfo);

        textInfo.setAlpha(0)
                .setPos(new V3(textInfo.getSize().getX(), 0));
        textInfo.registerEvent(PostTickEvent.class, event -> {
            val timeLeft = (sprout.getTimeRemove() - TimeUtil.millis()) / 1_000;
            val minutes = timeLeft / 60;
            val seconds = timeLeft % 60;
            textInfo.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_TIME_LEFT,
                    String.format("%02d:%02d", minutes, seconds));
        });
    }

    public void removeSprout(String fieldName) {
        val field = fieldService.getField(fieldName);
        if (field == null) return;
        val sprout = field.getSprout();

        field.setSprout(null);
        if (current == sprout) handleInfo(null);
        Overlay.remove(sprout.getTextInfo());
        noticeService.removeNotice(sprout.getNotice());
    }

}
