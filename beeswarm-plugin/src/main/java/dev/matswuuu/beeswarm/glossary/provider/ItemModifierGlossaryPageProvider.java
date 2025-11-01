package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.data.amulet.AmuletDefinitionData;
import dev.matswuuu.beeswarm.item.modifier.configuration.ItemModifierConfiguration;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryAmuletPageLoadPayload;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryItemModifierPageLoadPayload;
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
public class ItemModifierGlossaryPageProvider implements GlossaryPageProvider {

    ItemModifierConfiguration itemModifierConfiguration;

    @Override
    public String getPage() {
        return "item-modifier";
    }

    @Override
    public Object load(User gamePlayer) {
        var modifiers = itemModifierConfiguration.getStatModifiers().values();
        return new GlossaryItemModifierPageLoadPayload(getPage(), modifiers);
    }

}
