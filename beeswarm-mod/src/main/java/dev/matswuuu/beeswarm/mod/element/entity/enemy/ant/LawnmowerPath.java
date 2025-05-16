package dev.matswuuu.beeswarm.mod.element.entity.enemy.ant;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LawnmowerPath extends Mask {

    V3 start;
    V3 end;

    public LawnmowerPath(V3 start, V3 end) {
        this.start = start;
        this.end = end;

        setFrustumCulling(false);
        setWorldRenderDistance(32);
        setCarveSize(0);
        setOutline(12);
        setSizeX(40);
        setOutlineColor(Palette.RED_LIGHT);
        setOrigin(Relative.BOTTOM);
        setPos(start);

        val angleY = Math.atan2(start.getX() - end.getX(), end.getZ() - start.getZ()) * 57.29577951308232;
        val angleX = Math.atan2(end.getY() - start.getY(), start.setY(0).distance(end.setY(0)) * 57.29577951308232);
        setRotation(new V3(angleX - 90, angleY));
    }

    public void appear(double duration) {
        Animation.play(this, "appear", duration, EasingFunc.EASE_IN_OUT_QUAD, (e, progress) ->
                e.setSizeY(start.distance(end) * 16 * progress)
        ).onComplete(WorldContext::remove);
    }
    
}
