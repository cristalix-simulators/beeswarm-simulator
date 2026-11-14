package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.VisualUtils;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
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
    private static final V3 BAR_SIZE = new V3(120, 12);

    @Getter
    private final EntityLivingBase entity;
    private final Text text;
    private final ProgressBar healthBar;

    public MobHealthBar(EntityLivingBase entity) {
        this.entity = entity;

        setInset(10);
        setSpacing(8);
        setOutline(16.65);
        setScale(0.16);
        setColor(Palette.WORLD_GRAY);
        // Local -Y points up in a world context: the bottom of the bar sits at its position.
        setOrigin(0.5, 1, 0.5);
        setWorldRenderDistance(16);

        this.text = new Text()
                .setPos(new V3(0, 0, -0.02))
                .setOriginAndAlign(Relative.CENTER);
        this.healthBar = new ProgressBar(1, 0, Palette.RED)
                .setCarveSize(2)
                .setChangeSpeed(1)
                .setSize(BAR_SIZE)
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.CENTER);
        healthBar.getBar().setPosZ(-0.01);
        healthBar.getTextElement().setPosZ(-0.02);
        addChild(text, healthBar);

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
        double maxHealth = nbt.getDouble(MobNbt.MAX_HEALTH);
        double health = Math.max(0, entity.getHealth());

        text.setValue(String.format("%s §7Ур. %d", nbt.getString(MobNbt.DISPLAY_NAME), nbt.getInteger(MobNbt.LEVEL)));
        healthBar.setProgress(maxHealth > 0 ? Math.min(1, health / maxHealth) : 0);
        healthBar.setText(String.format("%s / %s",
                new BigNumber(Math.ceil(health)).getFormatted(),
                new BigNumber(Math.ceil(maxHealth)).getFormatted()));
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
