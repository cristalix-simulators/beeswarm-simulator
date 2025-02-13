package dev.matswuuu.beeswarm.mod.element.text;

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
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Objects;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class ScalingText extends CarvedRectangle {

    World world = Enginex.getWorld();
    Text textElement;

    @NonFinal
    double animationScale;

    public ScalingText(String text, V3 pos) {
        textElement = new Text(text)
                .setShadow(true)
                .setOriginAndAlign(Relative.LEFT)
                .setPos(4, 0, -0.02);

        setPos(pos);
        super.setColor(Palette.WHITE_0);
        setCarveSize(2.5);
        setScale(0);
        setSize(new V3(textElement.getSize().getX() + 8, textElement.getSize().getY() + 8));
        setOrigin(Relative.CENTER);
        addChild(textElement);

        registerEvents();
        playAnimation();
    }

    public void playAnimation() {
        Animation.play(this, "scale", 0.3, (element, progress) ->
                animationScale = progress
        ).playAfter(0.6, (element, progress) -> {
        }).playAfter(0.3, (element, progress) ->
                animationScale = 1 - progress
        ).onComplete((element) -> WorldContext.remove(this));
    }

    public void registerEvents() {
        registerEvent(PreTickEvent.class, event -> {
            if (!Objects.equals(world, Enginex.getWorld())) WorldContext.remove(this);
        });
        registerEvent(PreRenderEvent.class, event -> GL11.glDepthFunc(GL11.GL_ALWAYS));
        registerEvent(PostRenderEvent.class, event -> GL11.glDepthFunc(GL11.GL_LEQUAL));
        registerPreTransform();
    }

    protected void registerPreTransform() {
        registerEvent(PreTransformEvent.class, event -> {
            val player = Enginex.getPlayer().getRenderingEntity();
            setRotation(new V3(-player.getRotationPitch(), player.getRotationYaw(), 0));
            setPos(pos.add(0, 0.01 * (double) Enginex.getPartialTicks(), 0));
            val distance = Enginex.getGameSettings().getInterpolatedPlayerPos().clone()
                    .add(0, player.getEyeHeight(), 0).distance(getPos());
            setScale(distance * 0.05  * animationScale);
        });
    }

    @Override
    public ScalingText setColor(Color color) {
        textElement.setColor(color);
        return this;
    }

}