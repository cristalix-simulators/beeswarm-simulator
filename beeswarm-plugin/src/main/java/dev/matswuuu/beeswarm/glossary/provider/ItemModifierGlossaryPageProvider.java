package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.item.modifier.configuration.ItemModifierConfiguration;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryItemModifierPageLoadPayload;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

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
