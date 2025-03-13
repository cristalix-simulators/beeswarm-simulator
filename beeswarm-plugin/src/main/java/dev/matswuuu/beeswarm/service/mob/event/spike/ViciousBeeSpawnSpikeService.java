package dev.matswuuu.beeswarm.service.mob.event.spike;

import dev.matswuuu.beeswarm.configuration.mob.event.RogueViciousBeeProperties;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike.SmallSpikeToken;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.service.time.DayTimeService;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ViciousBeeSpawnSpikeService {

    RogueViciousBeeProperties viciousBeeProperties;
    FieldService fieldService;
    TokenService tokenService;

    public void spawnSpike(long lifeTime) {
        var fields = viciousBeeProperties.getFields();
        var field = fieldService.getField(RandomUtil.getRandomElement(fields));
        var spawnLocation = field.getRandomFlowerBlock().getLocation();

//        var spikeToken = SmallSpikeToken.builder()
//                .name()
//                .location(spawnLocation)
//                .expireAfter(lifeTime)
//                .build();
//        tokenService.addToken(spikeToken);
    }

}
