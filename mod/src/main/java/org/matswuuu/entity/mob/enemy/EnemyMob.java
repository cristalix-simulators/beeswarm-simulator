package org.matswuuu.entity.mob.enemy;

import dev.xdark.clientapi.event.render.RenderTickPost;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class EnemyMob extends AbstractEntity {
    final V3 spawnLoc;
    final int despawnRadius;
    final int maxHealth;

    int health;
    ProgressBar progressBar;
    long lastAttack = 0;
    boolean isThirdPerson;
    int doneDamage = 0;

    public EnemyMob(UUID uuid, String world, double speed, ItemStack texture, float width, float height,
                    V3 spawnLoc, int despawnRadius, int maxHealth) {
        super(uuid, world, speed, texture, width, height);
        this.spawnLoc = spawnLoc;
        this.despawnRadius = (int) Math.pow(despawnRadius, 2);
        this.maxHealth = maxHealth;
        this.health = maxHealth;

        onWorldChanges((e, previousWorldName, currentWorldName) -> entityDies());

        Enginex.registerEvent(RenderTickPost.class, (event) ->
                isThirdPerson = (int) Enginex.getClientApi().settingsManager().getOptionValue("thirdPersonView") == 2);
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(spawnLoc.getX(), spawnLoc.getY(), spawnLoc.getZ());
        addEntityBar();
    }

    @Override
    public void removeEntity() {
        super.removeEntity();
        WorldContext.remove(progressBar);
    }

    protected void attack() {
        val current = System.currentTimeMillis();
        if (lastAttack > current - 1_000) return;

        System.out.println(this);
        lastAttack = current;
        new ModTransfer()
                .writeUUID(uuid)
                .writeInt(health)
                .send("bss:mobattack_player");
    }

    private void addEntityBar() {
        progressBar = (ProgressBar) new ProgressBar(1, 0, Palette.RED.getColor())
                .setChangeSpeed(1)
                .setCarveSize(0.5)
                .setOrigin(new V3(0.5, 0.5, 0.5))
                .setSize(new V3(30, 3, 0))
                .setColor(Palette.WORLD_GREY);
        progressBar.getBar().getPos().setZ(-0.01);
        progressBar.getText().setScale(new V3(0.15, 0.15, 0.15)).getPos().setZ(-0.015);

        progressBar.onPreTransform((element) -> {
            updateBarPos();
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            element.getRotation()
                    .setY(renderViewEntity.getPrevRotationYaw())
                    .setX(-renderViewEntity.getPrevRotationPitch());

            if (isThirdPerson)
                element.getRotation().add(0, 180, 0).multiply(new V3(-1, 1, 1));
        });

        progressBar.onPreTick((element) -> {
            progressBar.setProgress((double) health / maxHealth);

            val formattedHealth = Utils.format(health) + "/" + Utils.format(maxHealth);

            progressBar.getText().setValue(formattedHealth);
            progressBar.getBar().setColor(Palette.RED.getColor().progressTo(Palette.GREEN.getColor(), progressBar.getRenderProgress()).setA(1.0));

            val barSize = Math.min(maxHealth / 20, 1);
            val size = progressBar.getSize().setX(barSize * 30);

            progressBar.setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
            updateBarPos();
        });

        WorldContext.add(progressBar);
    }

    private void updateBarPos() {
        val box = entity.getEntityBoundingBox();
        val entityHeight = box.getMaxY() - box.getMinY();
        val partialTicks = Enginex.getRenderPartialTicks();

        val lastX = entity.getLastX();
        val lastY = entity.getLastY();
        val lastZ = entity.getLastZ();

        val x = lastX + (entity.getX() - lastX) * partialTicks;
        val y = lastY + (entity.getY() - lastY) * partialTicks + entityHeight + 0.75;
        val z = lastZ + (entity.getZ() - lastZ) * partialTicks;

        progressBar.setPos(new V3(x, y, z));
    }
}
