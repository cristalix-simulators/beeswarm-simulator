package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.entity.mob.event.EventMobService;
import dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.configuraiton.RogueViciousBeeConfiguration;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.world.CollidableObjectService;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.common.item.ItemBuilder;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;
import ru.cristalix.core.tab.ITabService;

import java.time.Duration;
import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RogueViciousBeeManager {

    private static final ItemStack SPIKE = ItemBuilder.of(Material.CLAY_BALL)
            .nbt("beeswarm", "spike")
            .build();

    Multimap<String, SummonSpike> summonSpikes = HashMultimap.create();
    @Getter
    Set<RogueViciousBee> viciousBees = new HashSet<>();
    GamePlayerService gamePlayerService;
    CollidableObjectService collidableObjectService;
    EventMobService eventMobService;
    RewardService rewardService;
    ITabService tabService;
    RogueViciousBeeConfiguration configuration;

    public Set<String> getSpawnFields() {
        return configuration.getSpawnFields();
    }

    public void spawnSummonSpike(Field field) {
        var location = field.getRandomFlowerBlock().getLocation().clone().add(0.5, 0, 0.5);
        var entity = location.getWorld().spawn(location, ArmorStand.class);
        entity.setGravity(false);
        entity.setSilent(true);
        entity.setInvulnerable(true);
        entity.setVisible(false);
        entity.setCanTick(false);
        entity.setSmall(true);
        entity.setHelmet(SPIKE);

        var fieldName = field.getName();
        var spike = new SummonSpike(field, entity);
        summonSpikes.put(fieldName, spike);
        collidableObjectService.addCollidable(spike);

        MessageUtil.sendAll(Palette.GREEN_LIGHT, I18N.BEESWARM_ROGUE_VICIOUS_BEE_SPAWN_SPIKE,
                I18NPattern.PREPOSITIONAL_FIELD_LOCALIZED_NAME_PATTERN.formatted(fieldName));

        log.info("Spawn rogue vicious bee summon spike on {}:(x: {}, y: {}, z: {})",
                fieldName, location.getX(), location.getY(), location.getZ());
    }

    public void removeSummonSpikes() {
        for (var summonSpike : summonSpikes.values()) {
            summonSpike.entity().remove();
            collidableObjectService.removeCollidable(summonSpike);
        }
        summonSpikes.clear();
    }

    private int countMobHealth(Field field, int health) {
        for (var user : gamePlayerService.<User>getOnlineGamePlayers()) {
            var bees = user.getBees();
            var total = bees.stream()
                    .filter(Objects::nonNull)
                    .mapToInt(Bee::getLevel)
                    .sum();
            health += total / 5 * bees.size();
        }

        var beesRequired = field.getBeesRequired();
        return beesRequired == 0 ? health : health * beesRequired / 10;
    }

    private RogueViciousBee spawnViciousBee(Field field, Location spawnLocation, UUID founderId) {
        var entityProperties = configuration.getEntity();
        var maxHealth = countMobHealth(field, entityProperties.getBasicHealth());
        var level = field.getBeesRequired() / 3 + 1;
        var gifted = RandomUtils.nextDouble(0, 1) <= entityProperties.getGiftedChance();
        var area = field.getBoundingBox().clone();
        area.setHeight(0);

        var viciousBee = RogueViciousBee.builder()
                .name("rogue-vicious-bee")
                .level(level)
                .width(entityProperties.getWidth())
                .height(entityProperties.getHeight())
                .speed(entityProperties.getSpeed())
                .maxHealth(maxHealth)
                .modelPath(entityProperties.getModelPath())
                .boundingBox(entityProperties.getBoundingBox())
                .fieldName(field.getName())
                .area(area)
                .founderRewardPercent(entityProperties.getFounderRewardPercent())
                .reward(entityProperties.getReward())
                .giftedReward(entityProperties.getGiftedReward())
                .gifted(gifted)
                .founderId(founderId)
                .build();
        viciousBee.createEntity(spawnLocation, founderId);
        eventMobService.addMob(viciousBee);
        return viciousBee;
    }

    public void spawnViciousBee(User gamePlayer, SummonSpike summonSpike) {
        summonSpike.entity().remove();
        var field = summonSpike.field();
        var fieldName = field.getName();
        summonSpikes.remove(fieldName, summonSpike);

        var playerId = gamePlayer.getId();
        var location = summonSpike.getLocation();
        var viciousBee = spawnViciousBee(field, location, playerId);
        viciousBees.add(viciousBee);

        tabService.getDefaultTabView().getFormattedComponent(playerId).thenAccept(component -> {
            var localizedField = I18NPattern.PREPOSITIONAL_FIELD_LOCALIZED_NAME_PATTERN.formatted(fieldName);
            MessageUtil.sendAll(
                    Palette.GREEN_LIGHT,
                    viciousBee.isGifted() ? I18N.BEESWARM_ROGUE_VICIOUS_BEE_FOUND_SPIKE : I18N.BEESWARM_ROGUE_VICIOUS_BEE_FOUND_GIFTED_SPIKE,
                    component.toLegacyText(), localizedField
            );
        });

        log.info("{} found rogue vicious bee on {}:(x: {}, y: {}, z: {})",
                gamePlayer.getId(), fieldName, location.getX(), location.getY(), location.getZ());
    }

    private void removeViciousBee(RogueViciousBee viciousBee) {
        viciousBee.getEntity().die();
        eventMobService.removeMob(viciousBee);
    }

    public void removeViciousBees() {
        for (var viciousBee : viciousBees) {
            removeViciousBee(viciousBee);
            MessageUtil.sendAll(viciousBee.isGifted() ?
                    I18N.BEESWARM_ROGUE_VICIOUS_BEE_FLEW_AWAY : I18N.BEESWARM_ROGUE_VICIOUS_BEE_GIFTED_FLEW_AWAY);
        }
        viciousBees.clear();
    }

    public void defeatViciousBee(RogueViciousBee viciousBee) {
        removeViciousBee(viciousBee);
        viciousBees.remove(viciousBee);

        var localizedField = I18NPattern.PREPOSITIONAL_FIELD_LOCALIZED_NAME_PATTERN.formatted(viciousBee.getFieldName());
        MessageUtil.sendAll(
                Palette.GREEN_LIGHT,
                true,
                viciousBee.isGifted() ? I18N.BEESWARM_ROGUE_VICIOUS_BEE_DEFEATED : I18N.BEESWARM_ROGUE_VICIOUS_BEE_GIFTED_DEFEATED,
                localizedField
        );

        var founderId = viciousBee.getFounderId();
        var health = viciousBee.getMaxHealth();
        var rewards = viciousBee.isGifted() ? viciousBee.getGiftedReward() : viciousBee.getReward();
        var dealtDamageMap = viciousBee.getDealtDamageMap();

        for (var e : dealtDamageMap.entrySet()) {
            var playerId = e.getKey();
            var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
            if (gamePlayer == null) continue;

            var damage = e.getValue();
            var damagePercent = (double) damage / health;
            if (playerId.equals(founderId)) {
                damagePercent = Math.min(1, damagePercent + viciousBee.getFounderRewardPercent());
            }

            rewardService.reward(
                    gamePlayer,
                    viciousBee.isGifted() ? I18N.BEESWARM_CHAT_REWARD_ROGUE_VICIOUS_BEE : I18N.BEESWARM_CHAT_REWARD_ROGUE_VICIOUS_BEE_GIFTED,
                    null,
                    rewards,
                    damagePercent
            );
        }
    }

    public int getSpikeAmount() {
        return configuration.getSpikeAmount();
    }

    public Duration getSpikeAppearDelay() {
        return configuration.getSpikeAppearDelay();
    }

    public Duration getSpikeLifetime() {
        return configuration.getSpikeLifetime();
    }

    public void damage(User gamePlayer) {
        var damage = configuration.getSpikeDamage();
        gamePlayer.getPlayer().damage(damage);
    }

}
