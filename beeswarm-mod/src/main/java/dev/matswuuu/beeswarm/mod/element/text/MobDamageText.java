package dev.matswuuu.beeswarm.mod.element.text;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.xdark.clientapi.entity.Entity;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.function.Function;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MobDamageText extends ScalingText {

    Entity entity;

    public MobDamageText(String text, Entity entity) {
        super(text, new V3());
        this.entity = entity;
    }

    @Override
    public V3 getPos() {
        val bb = entity.getEntityBoundingBox();
        val entityHeight = bb.getMaxY() - bb.getMinY();
        val x = entity.getX();
        val y = entity.getY() + entityHeight * 0.7 + entityHeight;
        val z = entity.getZ();
        val pos = new V3(x, y, z);
        setPos(pos);
        return pos;
    }

    @Override
    public void registerPreTransform() {
        val y = RandomUtils.nextDouble(0, 0.05);
        registerEvent(PreTransformEvent.class, event -> {
            val player = Enginex.getPlayer().getRenderingEntity();
            setRotation(new V3(-player.getRotationPitch(), player.getRotationYaw(), rotation.getZ()));

            setOffsetY(offset.getY() + y * (double) Enginex.getPartialTicks());
            val distance = Enginex.getGameSettings().getInterpolatedPlayerPos().clone()
                    .add(0, player.getEyeHeight(), 0).distance(getPos());
            setScale(distance * 0.05 * animationScale);
        });
    }

    @Override
    public void playAnimation() {
        animationScale = 1;
        Animation.play(this, "scale", RandomUtils.nextDouble(0.4, 1.2), (element, progress) ->
                animationScale = 1 - progress + 0.5
        ).onComplete((element) -> WorldContext.remove(this));
    }

}
