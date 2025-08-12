package dev.matswuuu.beeswarm.rogueviciousbee;

import dev.matswuuu.beeswarm.world.ElementWorldChangeEvent;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Spike extends AbstractElement<Spike> {

    private static final ItemStack SPIKE = ItemBuilder.builder(Items.CLAY_BALL)
            .tagInfo("beeswarm", "spike")
            .get();
    private static final List<V3> VERTICES = new ArrayList<>();

    static {
        val angles = 12;
        for (var i = 0; i < angles; i++) {
            val radians = Math.toRadians(i * (360D / angles));
            val x = Math.sin(radians);
            val z = Math.cos(radians);
            VERTICES.add(new V3(x, 0, z));
        }
    }

    String worldName;
    long created = System.currentTimeMillis();
    long spawnTime;
    long removeTime;

    @NonFinal
    EntityArmorStand entity;

    public Spike(String worldName, long spawnTime, long removeTime, V3 pos) {
        this.worldName = worldName;
        this.spawnTime = spawnTime;
        this.removeTime = removeTime;

        setPos(pos.add(new V3(0, 0.02, 0)));
        setColor(Palette.RED.alpha(0));
        setOrigin(new V3(0.5, 0, 0.5));

        registerEvent(ElementWorldChangeEvent.class, event ->
                setEnabled(event.getTo().equals(worldName)));

        SimpleAnimation.playColor(
                this,
                Palette.RED,
                (spawnTime - created) / 1000D,
                Animation.DEFAULT_OUT_ANIMATION
        );
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        if (entity != null) return;

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.disableCull();

        val tessellator = Enginex.getTessellator();
        val bufferBuilder = Enginex.getBufferBuilder();

        applyColor();
        bufferBuilder.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);

        val diff = System.currentTimeMillis() - created;
        val radius = diff / 900D;
        for (var v : VERTICES) {
            v = v.multiply(radius);
            bufferBuilder.pos(v.getX(), v.getY(), v.getZ()).endVertex();
        }

        tessellator.draw();

        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }

    public void spawnSpike() {
        if (!isEnabled()) return;

        val world = Enginex.getWorld();
        entity = (EntityArmorStand) Enginex.getClientApi().entityProvider()
                .newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(true);
        entity.setInvisible(true);
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, SPIKE);
        entity.teleport(pos.getX(), pos.getY(), pos.getZ());
        world.spawnEntity(entity);
    }

    public void removeSpike() {
        if (entity == null) return;
        val world = Enginex.getWorld();
        world.removeEntity(entity);
    }

}
