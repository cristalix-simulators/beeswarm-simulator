package dev.matswuuu.beeswarm.bee.ability.listener.easterbunny;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.entity.mob.celebration.easter.EasterBunny;
import dev.matswuuu.beeswarm.event.effect.EffectEndEvent;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.hive.bee.ability.easterbunny.EasterBunnyAbility;
import dev.matswuuu.beeswarm.stat.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.AxisAlignedBB;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Rabbit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectTokenEasterBunnyEventListener {

    Multimap<UUID, EasterBunny> bunnies = HashMultimap.create();
    FieldService fieldService;

    @BukkitSync
    @Scheduled(fixedRate = 200)
    public void update() {
        var current = System.currentTimeMillis();
        bunnies.entries().removeIf(e -> {
            var bunny = e.getValue();
            var radius = bunny.getRadius();
            var entity = bunny.getEntity();

            var bb = new AxisAlignedBB(
                    entity.getX() - radius, entity.getY() - radius, entity.getZ() - radius,
                    entity.getX() + radius, entity.getY() + radius, entity.getZ() + radius
            );

            var playerId = bunny.getPlayerId();
            var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
            var entities = bunny.getEntity().getWorld().getEntities(
                    entity, bb, v -> v.getUniqueID().equals(playerId));

            if (entities.isEmpty() && bunny.isNear()) {
                bunny.setNear(false);
                new EffectEndEvent<>(gamePlayer, bunny.getEffect()).callEvent();
            } else if (!entities.isEmpty() && !bunny.isNear()) {
                bunny.setNear(true);
                new EffectStartEvent<>(gamePlayer, bunny.getEffect()).callEvent();
            }

            if (current > bunny.getDieTime()) {
                entity.die();
                return true;
            }

            return false;
        });
    }

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<EasterBunnyAbility> event) {
        var gamePlayer = event.getGamePlayer();
        var field = fieldService.getField(event.getFlowerBlock());
        if (field == null) return;

        var playerId = gamePlayer.getId();
        var ability = event.getToken();
        var spawnLocation = field.getBoundingBox().getMid();
        var easterBee = gamePlayer.getBees().getUniqueBee("easter");
        var lifetime = ability.getLifetime() + ability.getLifetimePerLevel() * easterBee.getLevel();

        for (var bunny : ability.getBunnies()) {
            var rabbitType = bunny.type();
            var effect = EffectContainer.builder()
                    .effectId("easter-bunny")
                    .texture("easter-bunny-" + rabbitType.name().toLowerCase())
                    .localizedName(I18N.BEESWARM_BEE_ABILITY_EASTER_BUNNY_LOCALIZED_NAME)
                    .buffs(bunny.buffs())
                    .duration(lifetime / 1_000D)
                    .isRestoringDuration(false)
                    .shouldBeSaved(false)
                    .build();
            effect.resetTime();

            var easterBunny = EasterBunny.builder()
                    .entityTypeId(EntityType.RABBIT.typeId)
                    .dieTime(System.currentTimeMillis() + lifetime)
                    .playerId(playerId)
                    .rabbitType(rabbitType)
                    .radius(ability.getRadius())
                    .effect(effect)
                    .build();
            easterBunny.createEntity(spawnLocation, playerId);
            bunnies.put(playerId, easterBunny);
        }
    }

}
