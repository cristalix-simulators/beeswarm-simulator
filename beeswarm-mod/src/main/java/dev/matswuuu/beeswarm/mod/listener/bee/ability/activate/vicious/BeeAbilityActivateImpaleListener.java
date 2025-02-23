package dev.matswuuu.beeswarm.mod.listener.bee.ability.activate.vicious;

import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.Container;

import java.util.Comparator;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeAbilityActivateImpaleListener implements EventListener<BeeAbilityActivateEvent> {

    private static final ItemStack STINGER = ItemBuilder.builder(Item.of(337))
            .tagCompound("beeswarm", "spike")
            .get();

    BeeService beeService;

    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().equals("impale")) return;

        val targetMob = beeService.getTargetMobs().stream()
                .min(Comparator.comparing(mob ->
                        mob.getLocation().squaredDistance(EntityUtil.getPlayerV3())))
                .orElse(null);
        if (targetMob == null) return;

        val world = Enginex.getWorld();
        val entityProvider = Enginex.getClientApi().entityProvider();
        val entity = (EntityArmorStand) entityProvider.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, STINGER);
        entity.setInvisible(true);
        world.spawnEntity(entity);

        Animation.play(new Container(), "scale", 0.75, EasingFunc.EASE_IN_QUINT, (e, progress) -> {
            val location = targetMob.getLocation();
            entity.teleport(location.getX(), location.getY() + 1, location.getZ());

            progress = Math.min(0.7, progress + 0.3);
            entity.scale(progress, progress, progress);
        }).onStop(__ -> world.removeEntity(entity));
    }

}
