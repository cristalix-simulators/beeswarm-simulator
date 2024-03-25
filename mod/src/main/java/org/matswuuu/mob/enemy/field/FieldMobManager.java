package org.matswuuu.mob.enemy.field;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.event.render.RenderTickPost;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityManagerImpl;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class FieldMobManager implements EntityManager {
    final Map<UUID, FieldMobEntity> mobs = new HashMap<>();
    final EntityManagerImpl entityManager;
    final BeeManager beeManager;

    boolean isThirdPerson;

    public FieldMobManager(WorldsManager worldsManager, EntityManagerImpl entityManager,
                           BeeManager beeManager) {
        this.entityManager = entityManager;
        this.beeManager = beeManager;

        Enginex.registerEvent(GameLoop.class, event -> {
            for (val mob : mobs.values())
                attackPlayer(mob);
        });
        Enginex.registerEvent(RenderTickPost.class, (event) ->
                this.isThirdPerson = (int) Enginex.getClientApi().settingsManager().getOptionValue("thirdPersonView") == 2);

        ModTransfer.registerChannel("bss:create_field_mob", this::createEntity);
        ModTransfer.registerChannel("bss:remove_field_mob", data ->
                removeMob(mobs.get(data.readUUID())));
        ModTransfer.registerChannel("bss:bee_deal_damage", this::dealDamage);

        worldsManager.onWorldChange(this::changeWorld);
    }

    private void changeWorld(World previousWorld, World currentWorld) {
        for (val mob : mobs.values())
            removeMob(mob);
    }

    @Override
    public void createEntity(ModTransfer data) {
        val uuid = data.readUUID();
        val texture = data.readItem();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        val maxHealth = data.readInt();
        val despawnRadius = data.readInt();
        val speed = data.readDouble();
        val width = data.readFloat();
        val height = data.readFloat();

        val ep = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        val entity = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setInvisible(true);
        entity.setSmall(true);
        entity.setSize(width, height);
        entity.teleport(x, y, z);
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);

        val mob = new FieldMobEntity(uuid, speed, entity, new V3(x, y, z), despawnRadius, maxHealth);
        mob.setProgressBar(addEntityBar(entity, mob));
        mobs.put(uuid, mob);
        entityManager.spawnEntity(mob);

        val targetMobs = beeManager.getTargetMobs();
        targetMobs.add(mob);
    }

    private void removeMob(FieldMobEntity mob) {
        mobs.entrySet().removeIf(e -> e.getValue().equals(mob));
        entityManager.removeEntity(mob);
        beeManager.getTargetMobs().removeIf(m -> m.equals(mob));

        WorldContext.remove(mob.getProgressBar());
    }

    private void attackPlayer(FieldMobEntity mob) {
        val player = Enginex.getPlayer();
        val entity = (EntityArmorStand) mob.getEntity();
        val loc = getEntityV3(entity);
        val targetV3 = getEntityV3(player);

        val yaw = getYaw(loc, targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(mob.getSpawnLoc()) > Math.pow(mob.getDespawnRadius(), 2) ||
                (targetV3.squaredDistance(loc) > 100)) {
            removeMob(mob);

            new ModTransfer()
                    .writeUUID(mob.getUuid())
                    .send("bss:remove_mob");
            return;
        }

        if (loc.squaredDistance(targetV3) < 0.5) {
            val current = System.currentTimeMillis();

            if (mob.getLastAttack() < current - 1_000) {
                mob.setLastAttack(current);
                new ModTransfer()
                        .writeUUID(mob.getUuid())
                        .send("bss:mobattack_player");
            }
            return;
        }

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-mob.getSpeed());
        vector.add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

    private ProgressBar addEntityBar(EntityLivingBase entity, FieldMobEntity mob) {
        val progressBar = (ProgressBar) new ProgressBar(1.0, 0.0, Palette.RED.getColor())
                .setChangeSpeed(1.0)
                .setCarveSize(0.5)
                .setOrigin(new V3(0.5, 0.5, 0.5))
                .setSize(new V3(30.0, 3.0, 0.0))
                .setColor(Palette.WORLD_GREY);
        progressBar.getBar().getPos().setZ(-0.01);
        progressBar.getText().setScale(new V3(0.15, 0.15, 0.15)).getPos().setZ(-0.015);

        progressBar.onPreTransform((element) -> {
            updateBarPos(progressBar, entity);
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            element.getRotation()
                    .setY(renderViewEntity.getPrevRotationYaw())
                    .setX(-renderViewEntity.getPrevRotationPitch());
            if (isThirdPerson)
                element.getRotation().add(0.0, 180.0, 0.0).multiply(new V3(-1.0, 1.0, 1.0));
        });

        progressBar.onPreTick((element) -> {
            val health = mob.getHealth();
            val maxHealth = mob.getMaxHealth();

            progressBar.setProgress((double) health / maxHealth);

            var formattedHealth = Utils.format(Math.ceil(health));
            formattedHealth = formattedHealth + "/" + Utils.format(maxHealth);

            progressBar.getText().setValue(formattedHealth);
            progressBar.getBar().setColor(Palette.RED.getColor().progressTo(Palette.GREEN.getColor(), progressBar.getRenderProgress()).setA(1.0));

            val barSize = Math.min(maxHealth / 20.0, 1.0);
            val size = progressBar.getSize().setX(barSize * 30.0);

            progressBar.setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
            updateBarPos(progressBar, entity);
        });

        WorldContext.add(progressBar);
        return progressBar;
    }

    private void updateBarPos(ProgressBar element, EntityLivingBase entity) {
        val box = entity.getEntityBoundingBox();
        val entityHeight = box.getMaxY() - box.getMinY();
        val partialTicks = Enginex.getRenderPartialTicks();
        val x = entity.getLastX() + (entity.getX() - entity.getLastX()) * partialTicks;
        val y = entity.getLastY() + (entity.getY() - entity.getLastY()) * partialTicks + entityHeight + 0.75;
        val z = entity.getLastZ() + (entity.getZ() - entity.getLastZ()) * partialTicks;

        element.setPos(new V3(x, y, z));
    }

    private void dealDamage(ModTransfer data) {
        val damage = data.readInt();
        val uuid = data.readUUID();

        val mob = mobs.get(uuid);
        mob.setHealth(mob.getHealth() - damage);
        if (mob.getHealth() <= 0) {
            removeMob(mob);
            new ModTransfer()
                    .writeUUID(uuid)
                    .send("bss:defeat_mob");
        }
    }
}
