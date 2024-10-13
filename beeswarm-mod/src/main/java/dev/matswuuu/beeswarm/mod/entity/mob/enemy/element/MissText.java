package dev.matswuuu.beeswarm.mod.entity.mob.enemy.element;

import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PostRenderEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.renderer.contexts.WorldPostContext;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Objects;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MissText extends CarvedRectangle {

    World world = Enginex.getWorld();

    @NonFinal
    double animationScale;

    public MissText(double x, double y, double z) {
        val text = new Text("beeswarm.mob.miss")
                .setShadow(true)
                .setOriginAndAlign(Relative.LEFT)
                .setPos(4, 0, -0.02);

        setPos(x, y, z);
        setColor(Palette.BLACK.alpha(0.0));
        setCarveSize(2.5);
        setScale(0);
        setSize(new V3(text.getSize().getX() + 8, text.getSize().getY() + 8, 0));
        setOrigin(Relative.CENTER);
        addChild(text);

        registerEvent(PreTickEvent.class, event -> {
            if (!Objects.equals(world, Enginex.getWorld())) WorldPostContext.remove(this);
        });
        registerEvent(PreRenderEvent.class, event -> GL11.glDepthFunc(GL11.GL_ALWAYS));
        registerEvent(PostRenderEvent.class, event -> GL11.glDepthFunc(GL11.GL_LEQUAL));
        registerEvent(PreTransformEvent.class, event -> {
            val player = Enginex.getPlayer().getRenderingEntity();
            setRotation(new V3(-player.getRotationPitch(), player.getRotationYaw(), 0));
            setPos(getPos().add(0, 0.01 * (double) Enginex.getPartialTicks(), 0));
            val distance = Enginex.getGameSettings().getInterpolatedPlayerPos().clone().add(0, player.getEyeHeight(), 0).distance(getPos());
            setScale(distance * 0.05 * animationScale);
        });

        Animation.play(this, "play", 0.3, (element, progress) ->
                animationScale = progress
        ).playAfter(0.6, (element, progress) -> {

        }).playAfter(0.3, (element, progress) ->
                animationScale = 1 - progress
        ).onComplete((element) -> WorldPostContext.remove(this));
    }
}