package dev.matswuuu.beeswarm.mod.listener.bee.ability.activate.vicious;

import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.Rotations;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.util.math.V3;

@Component
public class BeeAbilityActivateShootingSpikeListener implements EventListener<BeeAbilityActivateEvent> {

    private static final ItemStack STINGER = ItemBuilder.builder(Item.of(337))
            .tagCompound("beeswarm", "spike")
            .get();

    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().equals("shooting-spike")) return;

        val data = event.getData();
        val startPosition = data.readV3();
        val directions = data.readV3Set();

        val world = Enginex.getWorld();
        val entityProvider = Enginex.getClientApi().entityProvider();

        for (val direction : directions) {
            val yaw = (float) (Math.atan2(direction.getX(), -direction.getZ()) / Math.PI * 180);
            val entity = (EntityArmorStand) entityProvider.newEntity(EntityProvider.ARMOR_STAND, world);
            entity.setItemInSlot(EntityEquipmentSlot.HEAD, STINGER);
            entity.setHeadRotation(Rotations.of(90, yaw - 180, 0));
            entity.scale(0.3, 0.3, 0.3);
            entity.setInvisible(true);
            world.spawnEntity(entity);

            Animation.play(new Container(), "move", 1.5, EasingFunc.EASE_IN_QUINT, (e, progress) -> {
                val pos = startPosition.add(direction.multiply(10 * (progress + 0.05)));
                entity.teleport(pos.getX(), pos.getY(), pos.getZ());
            }).onStop(__ -> world.removeEntity(entity));
        }
    }

}
