package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.StatName;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.event.user.pollen.GamePlayerCollectPollenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.InfinitiveFlowerBlock;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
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
    GuideService guideService;

    public void collectPollen(User user, Location location, double collected) {
        var flowerBlock = fieldService.getFlowerBlock(location);
        if (flowerBlock != null) collectPollen(user, flowerBlock, collected);
    }

    public void collectPollen(User user, FlowerBlock flowerBlock, double collected) {
        collectPollen(user, flowerBlock, collected, List.of());
    }

    public void collectPollen(User user, FlowerBlock flowerBlock, double collected, List<String> instantStats) {
        var field = fieldService.getField(flowerBlock);
        if (field == null) return;

        if (user.getBees().getAmount() < field.getBeesRequired()) {
            log.warn("{}({}) collected pollen from unreachable field",
                    user.getPlayer().getName(), user.getId());
            return;
        }

        var flowerColor = flowerBlock.getColor();
        var statMap = user.getStatMap();
        var colorPollen = "%s_POLLEN".formatted(flowerColor);
        var fieldBoost = 1 + user.getEffects().entrySet(FieldEffectContainer.class).stream()
                .filter(c -> ((FieldEffectContainer) c.getValue()).getField().equals(field.getName()))
                .mapToDouble(c -> ((FieldEffectContainer) c.getValue()).getFieldBuffs().get(StatName.POLLEN))
                .sum();

        MinecraftServer.SERVER.postToMainThread(() -> {
            flowerBlock.decrease(1);

            var pollen = CalculationUtil.calculate(
                    user,
                    Map.of(),
                    Set.of(StatName.POLLEN, colorPollen),
                    Set.of(fieldBoost),
                    collected + flowerBlock.getValue()
            );
            var beforeCrit = pollen;
            pollen = CalculationUtil.crit(user, pollen);
            var crit = beforeCrit != pollen;

            var userPollen = user.getPollen();
            var userCapacity = user.getCapacity();
            if (!(flowerBlock instanceof InfinitiveFlowerBlock) && userPollen + pollen > userCapacity) {
                user.setPollen(Math.max(userPollen, userCapacity));
                return;
            }

            var event = new GamePlayerCollectPollenEvent(user, flowerBlock, field, pollen);
            event.callEvent();
            if (event.isCancelled()) return;

            var honey = 0D;
            if (flowerBlock.getGooRemoveTime() != 0) {
                honey += pollen * statMap.getValue(StatName.GOO);
            }

            var notConvertedPollen = pollen;
            var instantHoney = pollen * statMap.getValue(StatName.INSTANT_CONVERSION);
            honey += instantHoney;
            pollen -= instantHoney;

            var instantColorPollen = "INSTANT_%s_POLLEN".formatted(flowerColor);
            instantHoney = pollen * statMap.getValue(instantColorPollen);
            honey += instantHoney;
            pollen -= instantHoney;

            for (var instantStat : instantStats) {
                instantHoney = pollen * statMap.getValue(instantStat);
                honey += instantHoney;
                pollen -= instantHoney;
            }

            if (flowerBlock.getGooRemoveTime() != 0) {
                instantHoney = pollen * statMap.getValue(StatName.GOO_CONVERSION);
                honey += instantHoney;
                pollen -= instantHoney;
            }

            honey *= statMap.getValue(StatName.HONEY_PER_POLLEN);

            if (pollen >= 1 && !(flowerBlock instanceof InfinitiveFlowerBlock)) {
                playerService.addPollen(user, pollen);
            }

            if (honey >= 1) {
                playerService.addHoney(user, honey);
            }

            ModTransferManager.get().sendBulk(MessageChannel.SEND_CURSOR_MESSAGE, user,
                    (int) pollen,
                    (int) honey
            );
            ModTransferManager.get().sendBulk(MessageChannel.COLLECT_POLLEN_FLOWER_BLOCK, user,
                    flowerBlock.getLocation().toVector(),
                    flowerColor.name(),
                    notConvertedPollen,
                    crit
            );

            if (user.getGuideState().getIndex() == 2) {
                guideService.progress(user, 0, (int) notConvertedPollen);
            }
        });
    }

}
