package dev.matswuuu.beeswarm.mod.glossary.page.bee;

import dev.matswuuu.beeswarm.mod.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.glossary.page.GlossaryPageProvider;
import dev.matswuuu.beeswarm.mod.glossary.page.bee.element.BeeGlossaryPage;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;

@Component
public class BeeGlossaryPageProvider implements GlossaryPageProvider {

    @Override
    public AbstractGlossaryPage getPage() {
        return new BeeGlossaryPage();
    }

}
