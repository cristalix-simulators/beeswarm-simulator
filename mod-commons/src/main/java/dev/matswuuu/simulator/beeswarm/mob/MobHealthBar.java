package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.NumberUtils;
import dev.matswuuu.simulator.util.VisualUtils;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.util.TextUtil;
import lombok.Getter;

/**
 * Floats over a mob entity, facing the camera, and shows the mob's name and level and a bar of its
 * health. It follows the entity every frame; {@link #update()} reads the name, level and maximum
 * health from the entity's {@link MobNbt custom NBT} and the current health from the entity itself.
 */
public class MobHealthBar extends VerticalLayout {

    /**
     * How far above the top of the entity's hitbox, in blocks, the bar floats.
     */
    private static final double LIFT = 0.3;

    @Getter
    private final EntityLivingBase entity;
    private final Text displayNameText;
    private final Text levelText;
    private final Text healthText;
    private final Text healthPercentText;
    private final ProgressBar healthBar;

    public MobHealthBar(EntityLivingBase entity) {
        this.entity = entity;

        this.levelText = new Text()
                .setFont(Font.MINECRAFT_FIVE)
                .setShadow(true)
                .setPosZ(-0.02);
        VerticalLayout levelLayout = new VerticalLayout()
                .setInset(8)
                .setOutline(16.65)
                .setColor(Palette.WORLD_GRAY)
                .addChild(levelText);

        this.displayNameText = new Text()
                .setFont(Font.MINECRAFT_FIVE)
                .setShadow(true)
                .setPosZ(-0.02);
        VerticalLayout displayNameLayout = new VerticalLayout()
                .setInset(8)
                .setCarveSize(2)
                .setOutline(0)
                .setColor(Palette.BLACK_28)
                .addChild(displayNameText);

        this.healthText = new Text()
                .setFont(Font.MINECRAFT_FIVE)
                .setShadow(true)
                .setPos(new V3(4, 0, -0.05))
                .setOriginAndAlign(Relative.LEFT);
        this.healthPercentText = new Text()
                .setFont(Font.MINECRAFT_FIVE)
                .setShadow(true)
                .setColor(MinecraftColor.MINECRAFT_7)
                .setPos(new V3(-4, 0, -0.05))
                .setOriginAndAlign(Relative.RIGHT);
        this.healthBar = new ProgressBar()
                .setCarveSize(2)
                .setColor(Palette.WORLD_GRAY)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(healthText, healthPercentText);
        healthBar.getBar()
                .setColor(Palette.RED)
                .setOutline(16.65)
                .setPosZ(-0.01);

        HorizontalLayout topLayout = new HorizontalLayout()
                .setSpacing(10)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(levelLayout, displayNameLayout);
        topLayout.registerEvent(LayoutRescaleEvent.class, event -> {
            double textWidth = TextUtil.getTextWidth(healthText.getText())
                    + TextUtil.getTextWidth(healthPercentText.getText())
                    + 100;
            healthBar.setSize(new V3(Math.max(topLayout.getSizeX(), textWidth), 24));
        });

        setSpacing(8);
        setScale(0.16);
        // Local -Y points up in a world context: the bottom of the bar sits at its position.
        setOrigin(0.5, 1, 0.5);
        setWorldRenderDistance(16);
        addChild(topLayout, healthBar);

        VisualUtils.registerRotation(this);
        registerEvent(PreTickEvent.class, event -> follow());
        registerEvent(PreTransformEvent.class, event -> follow());
        update();
    }

    /**
     * Shows the mob's current name, level and health.
     */
    public void update() {
        NBTTagCompound nbt = entity.getCustomNbt();
        BigNumber maxHealth = new BigNumber(nbt.getDouble(MobNbt.MAX_HEALTH));
        BigNumber health = new BigNumber(entity.getHealth()).atLeast(BigNumber.ZERO);

        displayNameText.setValue(nbt.getString(MobNbt.DISPLAY_NAME));
        levelText.setValue(String.valueOf(nbt.getInteger(MobNbt.LEVEL)));

        double progress = health.divide(maxHealth).toDouble();
        healthBar.setProgress(progress);
        healthText.setValue(String.format("\uE19A %s / %s",
                health.getFormatted(), maxHealth.getFormatted()));
        healthPercentText.setValue(NumberUtils.formatPercent(progress) + "%");
    }

    /**
     * Moves the bar to just above the entity where it is drawn this frame.
     */
    private void follow() {
        float partialTicks = Enginex.getRenderPartialTicks();
        AxisAlignedBB box = entity.getEntityBoundingBox();
        double x = MathUtil.lerp(entity.getPrevX(), entity.getX(), partialTicks);
        double y = MathUtil.lerp(entity.getPrevY(), entity.getY(), partialTicks) + box.getMaxY() - box.getMinY() + LIFT;
        double z = MathUtil.lerp(entity.getPrevZ(), entity.getZ(), partialTicks);
        setPos(new V3(x, y, z));

        V3 size = getSize();
        double side = Math.max(size.getX(), size.getY());
        setRenderSize(new V3(side, side, side));
    }

}
