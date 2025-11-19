package dev.matswuuu.beeswarm.hud;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.passive.PassiveAbilityData;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.effect.CarvedRectangleRender;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.lwjgl.opengl.GL11;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class PassiveAbilityElement extends CarvedRectangle {

    double progress;

    public PassiveAbilityElement(PassiveAbility passiveAbility,
                                 PassiveAbilityData passiveData) {
        val image = new Image()
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER);
        ImageUtil.setTexture(image, passiveAbility.name().toLowerCase());

        val count = passiveData.getCount();
        val countText = new Text(String.valueOf(count))
                .setPos(new V3(-4, -4))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .setEnabled(count > 0);

        val tooltipData = TooltipData.builder()
                .title(String.format(I18NPattern.PASSIVE_NAME, passiveAbility.name()))
                .linesArray(I18N.BEESWARM_PASSIVE_TOOLTIP_DETAILS)
                .cornerColor(Palette.CYAN_LIGHT)
                .build();
        setTooltip(tooltipData);

        setCarveSize(2);
        setId(passiveAbility.name());
        setSize(new V3(42, 42));
        setColor(Palette.BLACK_62);
        setOriginAndAlign(Relative.CENTER);
        addChild(image, countText);

        registerEvent(MouseLeftClickEvent.class, event -> CommandUtils.sendCommand("tutorial"));
    }

    public void setTimer(long start, long end) {
        progress = (double) start / end;
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        super.render(partialTicks, mouseX, mouseY);

        GlStateManager.enableStencil();
        GlStateManager.stencilMask(0xFF);
        GlStateManager.clearStencil(0);
        GlStateManager.clear(GL11.GL_STENCIL_BUFFER_BIT);

        GlStateManager.stencilFunc(GL11.GL_ALWAYS, 1, 0xFFFFFFFF);
        GlStateManager.stencilOp(GL11.GL_REPLACE, GL11.GL_REPLACE, GL11.GL_REPLACE);
        GlStateManager.colorMask(false, false, false, false);

        drawProgressCircle();

        GlStateManager.colorMask(true, true, true, true);
        GlStateManager.stencilFunc(GL11.GL_EQUAL, 1, 0xFFFFFFFF);
        GlStateManager.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
        GlStateManager.stencilMask(0);

        CarvedRectangleRender.draw(
                size,
                Palette.WHITE_0,
                carveSize,
                carveCorners,
                outline,
                Palette.GREEN_LIGHT,
                carveOutlines,
                outlineGradientColor,
                outlineGradientHeight
        );
        GlStateManager.disableStencil();
    }

    private void drawProgressCircle() {
        val tessellator = Enginex.getTessellator();
        val builder = tessellator.getBufferBuilder();

        GlStateManager.disableTexture2D();
        GlStateManager.pushMatrix();
        GlStateManager.translate(size.getX() / 2, size.getY() / 2, 0);
        Palette.WHITE.apply();

        builder.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION);

        val radius = size.getX();
        val progressAngle = 180 * (1 - progress);
        val minAngle = -90 + progressAngle;
        val maxAngle = 270 - progressAngle;
        val step = (Math.abs(minAngle) + maxAngle) / 18;
        for (var angle = minAngle; angle <= maxAngle; angle = Math.min(angle + step, maxAngle)) {
            val radians = Math.toRadians(angle);
            val x = Math.cos(radians) * radius;
            val y = Math.sin(radians) * radius;
            builder.pos(x, y, 0).endVertex();
            builder.pos(0, 0, 0).endVertex();
            if (angle == maxAngle) break;
        }

        tessellator.draw();
        GlStateManager.popMatrix();
        GlStateManager.enableTexture2D();
    }

}
