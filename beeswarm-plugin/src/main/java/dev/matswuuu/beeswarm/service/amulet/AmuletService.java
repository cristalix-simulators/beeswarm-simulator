package dev.matswuuu.beeswarm.service.amulet;

import dev.matswuuu.beeswarm.configuration.amulet.AmuletDefinition;
import dev.matswuuu.beeswarm.configuration.amulet.AmuletProperties;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.handler.amulet.AmuletHandler;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletService {

    AmuletProperties amuletProperties;
    List<AmuletHandler> handlers;

    private AmuletDefinition getAmuletDefinition(String amuletName) {
        return amuletProperties.getAmuletMap().get(amuletName);
    }

    public Amulet generate(User gamePlayer, String amuletName) {
        var amuletDefinition = getAmuletDefinition(amuletName);

        var totalBuffs = new HashMap<String, Float>();
        for (var generator : handlers) {
                generator.generate(gamePlayer, amuletDefinition)
                    .forEach((key, value) -> totalBuffs.merge(key, value, Float::sum));
        }

        return Amulet.builder()
                .name(amuletName)
                .type(amuletDefinition.getType())
                .buffs(totalBuffs)
                .build();
    }

}
