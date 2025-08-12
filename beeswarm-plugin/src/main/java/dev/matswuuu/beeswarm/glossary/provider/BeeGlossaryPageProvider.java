package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.data.Stat;
import dev.matswuuu.beeswarm.data.bee.BeeAbilityData;
import dev.matswuuu.beeswarm.data.bee.BeeColor;
import dev.matswuuu.beeswarm.data.bee.BeeRarity;
import dev.matswuuu.beeswarm.data.bee.BeeTypeData;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.glossary.payload.bee.GlossaryBeePageLoadPayload;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.stat.data.CountableStat;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeGlossaryPageProvider implements GlossaryPageProvider {

    BeeService beeService;
    StatService statService;
    DescriptionService descriptionService;

    private Stat getStat(String name, float value) {
        var s = statService.getStat(name, value);
        return Stat.builder()
                .name(s.getName())
                .value(s.getValue())
                .defaultValue(s.getDefaultValue())
                .countable(s instanceof CountableStat)
                .build();
    }

    private Set<Stat> getStats(Map<String, Float> statMap) {
        var stats = new HashSet<Stat>();
        for (var e : statMap.entrySet()) {
            stats.add(getStat(e.getKey(), e.getValue()));
        }
        return stats;
    }

    @Override
    public String getPage() {
        return "bee";
    }

    @Override
    public Object load() {
        var typeMap = new LinkedHashMap<String, BeeTypeData>();
        for (var beeType : beeService.getBeeTypes()) {
            var abilities = new ArrayList<BeeAbilityData>();
            for (var ability : beeType.getAbilities().keySet()) {
                var description = descriptionService.getJsonDescription(ability);
                var data = new BeeAbilityData(ability, description, false);
                abilities.add(data);
            }

            var data = BeeTypeData.builder()
                    .name(beeType.getName())
                    .color(BeeColor.valueOf(beeType.getColor().name()))
                    .rarity(BeeRarity.valueOf(beeType.getRarity().name()))
                    .damage(beeType.getDamage())
                    .gatherAmount(beeType.getGatherAmount())
                    .productionAmount(beeType.getProductionAmount())
                    .passives(beeType.getPassives())
                    .giftedBonus(getStats(beeType.getGiftedBonus()))
                    .abilities(abilities)
                    .build();
            typeMap.put(beeType.getName(), data);
        }

        return new GlossaryBeePageLoadPayload(getPage(), typeMap);
    }

}
