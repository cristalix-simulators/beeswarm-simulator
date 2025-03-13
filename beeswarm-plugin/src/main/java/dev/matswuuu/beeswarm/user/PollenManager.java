package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.event.user.pollen.GamePlayerCollectPollenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.InfinitiveFlowerBlock;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PollenManager {

    BeeSwarmGamePlayerService playerService;
    FieldService fieldService;

    public double multiplyCritical(User user, double base) {
        var stats = user.getStatMap();

        if (RandomUtils.nextDouble(0, 1) <= stats.getValue(StatName.CRITICAL_CHANCE)) {
            base += base * stats.getValue(StatName.CRITICAL_POWER);
        }
        if (RandomUtils.nextDouble(0, 1) <= stats.getValue(StatName.SUPER_CRITICAL_CHANCE)) {
            base += base * stats.getValue(StatName.SUPER_CRITICAL_POWER);
        }

        return base;
    }

    public void collectPollen(User user, Location location) {
        var flowerBlock = fieldService.getFlowerBlock(location);
        if (flowerBlock != null) collectPollen(user, flowerBlock, flowerBlock.getValue());
    }

    public void collectPollen(User user, Location location, double collected) {
        var flowerBlock = fieldService.getFlowerBlock(location);
        if (flowerBlock != null) collectPollen(user, flowerBlock, collected);
    }

    public void collectPollen(User user, FlowerBlock flowerBlock, double collected) {
        var field = fieldService.getField(flowerBlock);
        if (field == null) return;

        if (ObjectUtils.countNotNull(user.getBees()) < field.getBeesRequired()) {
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

            var pollen = (multiplyCritical(user, collected) + flowerBlock.getValue()) *
                    statMap.getValue(StatName.POLLEN) *
                    statMap.getValue(colorPollen) *
                    fieldBoost;

            var userPollen = user.getPollen();
            var userCapacity = statMap.getValue(StatName.CAPACITY) * statMap.getValue(StatName.CAPACITY_MULTIPLIER);
            if (!(flowerBlock instanceof InfinitiveFlowerBlock) && userPollen + pollen > userCapacity) {
                user.setPollen(Math.max(userPollen, userCapacity));
                MessageUtil.sendMessage(user, "beeswarm.field.backpackisfull");
                return;
            }

            var event = new GamePlayerCollectPollenEvent(user, flowerBlock, field, pollen);
            event.callEvent();
            if (event.isCancelled()) return;

            var honey = 0D;
            if (flowerBlock.getGooRemoveTime() != 0) {
                honey += pollen * statMap.getValue(StatName.GOO);
            }

            var instantHoney = pollen * statMap.getValue(StatName.INSTANT_CONVERSION);
            honey += instantHoney;
            pollen -= instantHoney;

            var instantColorPollen = "INSTANT_%s_POLLEN".formatted(flowerColor);
            instantHoney = pollen * statMap.getValue(instantColorPollen);
            honey += instantHoney;
            pollen -= instantHoney;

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

            ModTransferManager.get().sendBulk(ModTransferChannel.SEND_CURSOR_MESSAGE, user,
                    (int) pollen,
                    (int) honey
            );
            ModTransferManager.get().sendBulk(ModTransferChannel.COLLECT_POLLEN_FLOWER_BLOCK, user,
                    flowerBlock.getLocation().toVector(),
                    flowerColor.name(),
                    (int) pollen
            );
        });
    }

}
