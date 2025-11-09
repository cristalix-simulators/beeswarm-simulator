package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.data.entity.bee.BeeAbilityData;
import dev.matswuuu.beeswarm.data.entity.bee.BeeColor;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryBeePageLoadPayload;
import dev.matswuuu.beeswarm.user.data.User;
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
    DescriptionService descriptionService;

    @Override
    public String getPage() {
        return "bee";
    }

    @Override
    public Object load(User gamePlayer) {
        var typeMap = new LinkedHashMap<String, BeeTypeData>();
        for (var beeType : beeService.getBeeTypes()) {
            var abilities = new ArrayList<BeeAbilityData>();
            for (var e : beeType.getAbilities().entrySet()) {
                var abilityName = e.getKey();
                var abilityProperties = e.getValue();
                var description = descriptionService.getJsonDescription(abilityName);
                var data = new BeeAbilityData(abilityName, description, abilityProperties.gifted());
                abilities.add(data);
            }

            var data = BeeTypeData.builder()
                    .name(beeType.getName())
                    .color(BeeColor.valueOf(beeType.getColor().name()))
                    .rarity(Rarity.valueOf(beeType.getRarity().name()))
                    .damage(beeType.getDamage())
                    .gatherAmount(beeType.getGatherAmount())
                    .productionAmount(beeType.getProductionAmount())
                    .passives(beeType.getPassives())
                    .giftedBonus(beeType.getGiftedBonus().values())
                    .abilities(abilities)
                    .build();
            typeMap.put(beeType.getName(), data);
        }

        return new GlossaryBeePageLoadPayload(getPage(), typeMap);
    }

}
