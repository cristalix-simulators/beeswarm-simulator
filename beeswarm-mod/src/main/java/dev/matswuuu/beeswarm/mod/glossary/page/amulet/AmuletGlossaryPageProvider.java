package dev.matswuuu.beeswarm.mod.glossary.page.amulet;

import dev.matswuuu.beeswarm.mod.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.glossary.page.GlossaryPageProvider;
import dev.matswuuu.beeswarm.mod.glossary.page.amulet.element.AmuletGlossaryPage;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

//@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletGlossaryPageProvider implements GlossaryPageProvider {

    @Override
    public AbstractGlossaryPage getPage() {
        return new AmuletGlossaryPage();
    }

}
