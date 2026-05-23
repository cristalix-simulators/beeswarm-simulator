package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.data.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.event.user.pollen.PlayerCollectPollenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import dev.matswuuu.beeswarm.field.flower.InfinitiveFlowerBlock;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.player.vip.VipService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.stat.data.StatMap;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Location;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PollenManager {

    BeeSwarmGamePlayerService playerService;
    FieldService fieldService;
    VipService vipService;
    GuideService guideService;

    private static float getStat(StatMap statMap, String statName, Calculation calculation) {
        var stats = calculation.getStats();
        return statMap.getValue(statName) + stats.getOrDefault(statName, 0F);
    }

    public void collectPollen(User user,
                              Location location,
                              PollenSource source,
                              double collected) {
        var flowerBlock = fieldService.getFlowerBlock(location);
        if (flowerBlock != null) {
            collectPollen(user, flowerBlock, source, collected);
        }
    }

    public CollectedPollenData collectPollen(User user,
                                             FlowerBlock flowerBlock,
                                             PollenSource source,
                                             double collected) {
        return collectPollen(user, flowerBlock, source, collected, List.of());
    }

    public CollectedPollenData collectPollen(User gamePlayer,
                                             FlowerBlock flowerBlock,
                                             PollenSource source,
                                             double collected,
                                             Collection<String> instantStats) {
        var calculation = new Calculation();
        calculation.setFunction(_ -> collected);
        calculation.setInstantStats(instantStats);
        return collectPollen(gamePlayer, flowerBlock, source, calculation);
    }

    public CollectedPollenData collectPollen(User gamePlayer,
                                             FlowerBlock flowerBlock,
                                             PollenSource source,
                                             Calculation calculation) {
        if (!flowerBlock.hasFlower() && source != PollenSource.BEE) return new CollectedPollenData();

        var field = fieldService.getField(flowerBlock);
        if (field == null) return new CollectedPollenData();

        if (gamePlayer.getBees().getAmount() < field.getBeesRequired()) {
            log.warn("{}({}) collected pollen from unreachable field",
                    gamePlayer.getPlayer().getName(), gamePlayer.getId());
            return new CollectedPollenData();
        }

        var flowerColor = flowerBlock.getColor();
        var statMap = gamePlayer.getStatMap();
        var colorPollen = "%s_POLLEN".formatted(flowerColor);
        var fieldBoost = 1 + gamePlayer.getEffects().entrySet(FieldEffectContainer.class).stream()
                .filter(c -> ((FieldEffectContainer) c.getValue()).getField().equals(field.getName()))
                .mapToDouble(c -> ((FieldEffectContainer) c.getValue()).getFieldBuffs().get(StatName.POLLEN).multipliedValue())
                .sum();

        var pollen = CalculationUtil.calculate(
                gamePlayer,
                Map.of(),
                Set.of(StatName.POLLEN, colorPollen),
                Set.of(fieldBoost),
                calculation.getFunction().apply(flowerBlock) + flowerBlock.getValue()
        );
        var beforeCrit = pollen;
        pollen = CalculationUtil.crit(gamePlayer, pollen);
        var crit = beforeCrit != pollen;

        MinecraftServer.SERVER.postToMainThread(() -> flowerBlock.decrease(calculation.getFlowerDecrease()));

        var userPollen = gamePlayer.getPollen();
        var userCapacity = gamePlayer.getCapacity();
        if (!(flowerBlock instanceof InfinitiveFlowerBlock) && userPollen >= userCapacity) {
            gamePlayer.setPollen(Math.max(userPollen, userCapacity));
            return new CollectedPollenData();
        }

        var honey = 0D;
        if (flowerBlock.containsState(FlowerStateKey.GOO)) {
            honey += pollen * getStat(statMap, StatName.GOO, calculation);
        }

        var notConvertedPollen = pollen;
        var instantHoney = pollen * getStat(statMap, StatName.INSTANT_CONVERSION, calculation);
        honey += instantHoney;
        pollen -= instantHoney;

        var instantColorPollen = "INSTANT_%s_CONVERSION".formatted(flowerColor);
        instantHoney = pollen * getStat(statMap, instantColorPollen, calculation);
        honey += instantHoney;
        pollen -= instantHoney;

        for (var instantStat : calculation.getInstantStats()) {
            instantHoney = pollen * getStat(statMap, instantStat, calculation);
            honey += instantHoney;
            pollen -= instantHoney;
        }

        if (flowerBlock.containsState(FlowerStateKey.GOO)) {
            instantHoney = pollen * getStat(statMap, StatName.GOO_CONVERSION, calculation);
            honey += instantHoney;
            pollen -= instantHoney;
        }

        honey *= getStat(statMap, StatName.HONEY_PER_POLLEN, calculation);

        if (honey >= 1) {
            playerService.addHoney(gamePlayer, honey);
        }

        if (!(flowerBlock instanceof InfinitiveFlowerBlock) && userPollen + pollen > userCapacity) {
            gamePlayer.setPollen(Math.max(userPollen, userCapacity));
            return new CollectedPollenData();
        }

        var event = new PlayerCollectPollenEvent(gamePlayer, flowerBlock, field, notConvertedPollen);
        event.callEvent();
        if (event.isCancelled()) {
            return new CollectedPollenData();
        }



        if (pollen >= 1 && !(flowerBlock instanceof InfinitiveFlowerBlock)) {
            playerService.addPollen(gamePlayer, pollen);
        }

        if (pollen >= 1 || honey >= 1) {
            ModTransferManager.get().sendBulk(MessageChannel.SEND_CURSOR_MESSAGE, gamePlayer,
                    (int) pollen,
                    (int) honey
            );
            ModTransferManager.get().sendBulk(MessageChannel.COLLECT_POLLEN_FLOWER_BLOCK, gamePlayer,
                    flowerBlock.getLocation().toVector(),
                    flowerColor.name(),
                    notConvertedPollen,
                    crit
            );
        }

        guideService.completeRequirement(gamePlayer, "collect-pollen", (int) notConvertedPollen);
        return new CollectedPollenData(honey, pollen, source);
    }

    public void collectPollen(User gamePlayer,
                              Collection<FlowerBlock> flowerBlocks,
                              Calculation calculation,
                              Bee bee,
                              AbstractAbility ability) {
        var honey = 0D;
        var pollen = 0D;

        for (var flowerBlock : flowerBlocks) {
            var data = collectPollen(
                    gamePlayer,
                    flowerBlock,
                    PollenSource.BEE_ABILITY,
                    calculation
            );
            honey += data.honey();
            pollen += data.pollen();
        }

        if (honey > 0 || pollen > 0) {
            var data = new CollectedPollenData(honey, pollen, PollenSource.BEE_ABILITY);
            data.setMetadata(CollectedPollenData.MetadataKey.BEE, bee);
            data.setMetadata(CollectedPollenData.MetadataKey.BEE_ABILITY, ability);
            vipService.sendCollectedInfo(gamePlayer, data);
        }
    }

}
