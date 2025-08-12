package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.data.Stat;
import dev.matswuuu.beeswarm.data.amulet.AmuletDefinitionData;
import dev.matswuuu.beeswarm.glossary.payload.amulet.GlossaryAmuletPageLoadPayload;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.stat.data.CountableStat;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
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
    public Object load() {
        var amuletMap = new LinkedHashMap<String, AmuletDefinitionData>();

        var amuletDefinitions = amuletService.getAmuletDefinitionMap().values();
        for (var amuletDefinition : amuletDefinitions) {
            var buffs = new ArrayList<AmuletDefinitionData.Buff>();
            for (var buff : amuletDefinition.getBuffs()) {
                var stat = statService.getDefaultStatMap().get(buff.getName());
                var statData = Stat.builder()
                        .name(stat.getName())
                        .value(stat.getValue())
                        .defaultValue(stat.getDefaultValue())
                        .countable(stat instanceof CountableStat)
                        .build();
                var data = AmuletDefinitionData.Buff.builder()
                        .stat(statData)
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
