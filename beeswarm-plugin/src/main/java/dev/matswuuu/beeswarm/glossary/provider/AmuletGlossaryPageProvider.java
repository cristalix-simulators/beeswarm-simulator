package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.data.item.amulet.AmuletDefinitionData;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryAmuletPageLoadPayload;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletGlossaryPageProvider implements GlossaryPageProvider {

    AmuletService amuletService;
    StatService statService;

    @Override
    public String getPage() {
        return "amulet";
    }

    @Override
    public Object load(User gamePlayer) {
        var amuletMap = new LinkedHashMap<String, AmuletDefinitionData>();

        var amuletDefinitions = amuletService.getAmuletDefinitionMap().values();
        for (var amuletDefinition : amuletDefinitions) {
            var buffs = new ArrayList<AmuletDefinitionData.Buff>();
            for (var buff : amuletDefinition.getBuffs()) {
                var stat = statService.getRegisteredStatMap().get(buff.getName());
                var data = AmuletDefinitionData.Buff.builder()
                        .stat(stat)
                        .min(buff.getMin())
                        .max(buff.getMax())
                        .probability(buff.getProbability())
                        .build();
                buffs.add(data);
            }

            var data = AmuletDefinitionData.builder()
                    .name(amuletDefinition.getName())
                    .type(amuletDefinition.getType())
                    .buffs(buffs)
                    .build();
            amuletMap.put(amuletDefinition.getName(), data);
        }

        return new GlossaryAmuletPageLoadPayload(getPage(), amuletMap);
    }

}
