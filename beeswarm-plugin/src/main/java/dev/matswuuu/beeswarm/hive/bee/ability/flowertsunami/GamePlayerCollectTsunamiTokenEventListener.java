package dev.matswuuu.beeswarm.hive.bee.ability.flowertsunami;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.InfinitiveFlowerBlock;
import dev.matswuuu.beeswarm.field.flower.TsunamiFlowerBlock;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.DefaultHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PlayerList;
import org.bukkit.Bukkit;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectTsunamiTokenEventListener {

    Collection<TsunamiFlowerBlock> transformedBlocks = new HashSet<>();
    FieldService fieldService;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        var current = System.currentTimeMillis();
        var iterator = transformedBlocks.iterator();

        while (iterator.hasNext()) {
            var tsunamiBlock = iterator.next();
            if (current < tsunamiBlock.getRemoveTime()) continue;

            fieldService.removeFlowerBlock(tsunamiBlock);
            fieldService.addFlowerBlock(tsunamiBlock.getOriginal());
            iterator.remove();
        }
    }

    private Field.FlowerColor getFlowerColor(User user) {
        var statMap = user.getStatMap();
        var map = new HashMap<Float, Field.FlowerColor>(){{
           put(statMap.get(StatName.RED_POLLEN).getValue(), Field.FlowerColor.RED);
           put(statMap.get(StatName.BLUE_POLLEN).getValue(), Field.FlowerColor.BLUE);
           put(statMap.get(StatName.WHITE_POLLEN).getValue(), Field.FlowerColor.WHITE);
        }};
        return Collections.max(map.entrySet(), Map.Entry.comparingByKey()).getValue();
    }

    @GenericEventHandler
    public void onEvent(UserCollectTokenEvent<FlowerTsunamiAbility> event) {
        var user = event.getGamePlayer();
        var ability = event.getToken();
        var beeLevel = user.getBees().getUniqueBee("flower").getLevel();
        var radius = ability.getRadius(beeLevel);
        var duration = ability.getDuration(beeLevel);
        var flowerColor = getFlowerColor(user);
        var location = ability.getLocation();
        var blocks = fieldService.getArea(location, radius);

        for (var flowerBlock : blocks) {
            if (flowerBlock instanceof TsunamiFlowerBlock ||
                    flowerBlock instanceof InfinitiveFlowerBlock) continue;

            var tsunamiBlock = TsunamiFlowerBlock.builder()
                    .fromInstance(flowerBlock)
                    .removeTime(System.currentTimeMillis() + duration)
                    .color(flowerColor)
                    .build();

            fieldService.removeFlowerBlock(flowerBlock);
            fieldService.addFlowerBlock(tsunamiBlock);
            transformedBlocks.add(tsunamiBlock);
        }

        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE, user,
                ability.getName(),
                location.toVector(),
                radius,
                flowerColor.name()
        );
    }

}
