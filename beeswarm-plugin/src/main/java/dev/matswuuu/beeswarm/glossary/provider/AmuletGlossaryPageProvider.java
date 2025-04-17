package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.amulet.service.AmuletService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletGlossaryPageProvider implements GlossaryPageProvider {

    AmuletService amuletService;

    @Override
    public String getPage() {
        return "amulet";
    }

    @Override
    public Object[] preload() {
        var args = new ArrayList<>();
        var amuletDefinitions = amuletService.getAmuletDefinitionMap().values();
        for (var amuletDefinition : amuletDefinitions) {
            Collections.addAll(args,
                    amuletDefinition.getType(),
                    amuletDefinition.getName()
            );
        }

        return args.toArray();
    }

    @Override
    public Object[] load(String key) {
        var amuletDefinition = amuletService.getAmuletDefinition(key);
        var args = new ArrayList<>();

        Collections.addAll(args, amuletDefinition.getType(), key);
        var buffs = new ArrayList<AmuletDefinition.Buff>();
        buffs.addAll(amuletDefinition.getGuaranteedBuffs());
        buffs.addAll(amuletDefinition.getPossibleBuffs());
        Collections.addAll(args, buffs.size());
        for (var buff : buffs) {
            Collections.addAll(args, buff.name(), buff.min(), buff.max());
        }

        return args.toArray();
    }

}
