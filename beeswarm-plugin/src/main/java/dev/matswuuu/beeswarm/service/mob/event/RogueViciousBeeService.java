package dev.matswuuu.beeswarm.service.mob.event;

import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.RogueViciousBee;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike.SmallSpikeToken;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;

@Service
public class RogueViciousBeeService {

//    Collection<> spikeTokens = new ArrayList<>();
    TokenService tokenService;

    public void removeSpikeToken(SmallSpikeToken spikeToken) {
//        spikeTokens.remove(spikeToken);
        tokenService.removeToken(spikeToken);
    }

    public void add(RogueViciousBee viciousBee) {

    }

    public void removeAll() {

    }

}
