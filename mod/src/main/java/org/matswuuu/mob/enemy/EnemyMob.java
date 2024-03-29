package org.matswuuu.mob.enemy;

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
    long health;
    ProgressBar progressBar;
    long lastAttack = 0;

    public EnemyMob(UUID uuid, double speed, ItemStack texture, float width, float height,
                    V3 spawnLoc, int despawnRadius, int maxHealth) {
        super(uuid, speed, texture, width, height);
        this.spawnLoc = spawnLoc;
        this.despawnRadius = despawnRadius;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        
        entity.teleport(spawnLoc.getX(), spawnLoc.getY(), spawnLoc.getZ());
        addEntityBar();
    }

    @Override
    public void remove() {
        super.remove();
        WorldContext.remove(progressBar);

        new ModTransfer()
                .writeUUID(uuid)
                .send("bss:remove_enemy_mob");
    }

    private void addEntityBar() {
        progressBar = (ProgressBar) new ProgressBar(1.0, 0.0, Palette.RED.getColor())
                .setChangeSpeed(1.0)
                .setCarveSize(0.5)
                .setOrigin(new V3(0.5, 0.5, 0.5))
                .setSize(new V3(30.0, 3.0, 0.0))
                .setColor(Palette.WORLD_GREY);
        progressBar.getBar().getPos().setZ(-0.01);
        progressBar.getText().setScale(new V3(0.15, 0.15, 0.15)).getPos().setZ(-0.015);

        progressBar.onPreTransform((element) -> {
            updateBarPos();
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            element.getRotation()
                    .setY(renderViewEntity.getPrevRotationYaw())
                    .setX(-renderViewEntity.getPrevRotationPitch());

            val thirdPerson = (int) Enginex.getClientApi().settingsManager().getOptionValue("thirdPersonView");
            if (thirdPerson == 3)
                element.getRotation().add(0.0, 180.0, 0.0).multiply(new V3(-1.0, 1.0, 1.0));
        });

        progressBar.onPreTick((element) -> {
            progressBar.setProgress((double) health / maxHealth);

            var formattedHealth = Utils.format(Math.ceil(health));
            formattedHealth = formattedHealth + "/" + Utils.format(maxHealth);

            progressBar.getText().setValue(formattedHealth);
            progressBar.getBar().setColor(Palette.RED.getColor().progressTo(Palette.GREEN.getColor(), progressBar.getRenderProgress()).setA(1.0));

            val barSize = Math.min(maxHealth / 20.0, 1.0);
            val size = progressBar.getSize().setX(barSize * 30.0);

            progressBar.setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
            updateBarPos();
        });

        WorldContext.add(progressBar);
    }

    private void updateBarPos() {
        val box = entity.getEntityBoundingBox();
        val entityHeight = box.getMaxY() - box.getMinY();
        val partialTicks = Enginex.getRenderPartialTicks();
        val x = entity.getLastX() + (entity.getX() - entity.getLastX()) * partialTicks;
        val y = entity.getLastY() + (entity.getY() - entity.getLastY()) * partialTicks + entityHeight + 0.75;
        val z = entity.getLastZ() + (entity.getZ() - entity.getLastZ()) * partialTicks;

        progressBar.setPos(new V3(x, y, z));
    }
}
