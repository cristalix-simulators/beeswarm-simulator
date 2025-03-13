package dev.matswuuu.beeswarm.service.mob.event;

import dev.matswuuu.beeswarm.configuration.mob.event.RogueViciousBeeProperties;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.RogueViciousBee;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike.SmallSpikeToken;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RogueViciousBeeService {

    RogueViciousBeeProperties rogueViciousBeeProperties;

    public void spawnViciousBee(@Nullable User founder) {
        // todo: Send message

//        var field = event.getToken().getField();
//        var maxHealth = eventMobManager.countMobHealth(field, configuration.getBasicHealth());
//        var player = event.getPlayer();
//        var level = field.getBeesRequired / 3 + 1;
//
//        var mob = RogueViciousBee.builder()
//                .name("rogue-vicious-bee")
//                .level(levels)
//                .width(0.6F)
//                .height(2.3F)
//                .speed(0.3)
//                .maxHealth(maxHealth)
//                .field(field)
//                .spawnArea(field.getBoundingBox())
//                .found(player.getUniqueId())
//                .build();
//
//        var spawnLocation = field.getBoundingBox().getMid().clone().add(0.5, 3, 0.5);
//        var spawnMessage = I18n.of("beeswarm.rogueviciousbee.found",
//                player.getName(), field.getLocalizedName());
//        new EventMobSpawnEvent<>(mob, spawnLocation, spawnMessage).callEvent();
//
//        for (var user : fieldService.getUsersOnField(field)) {
//            user.getTargetMobs().add(mob);
//            ModTransferManager.get().send(ModTransferChannel.TARGET_MOB_ADD, user, mob.getUuid());
//        }
    }

    public void removeAll() {

    }

}
