package dev.matswuuu.beeswarm.mod.glossary.page.bee;

import dev.matswuuu.beeswarm.mod.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.glossary.page.GlossaryPageProvider;
import dev.matswuuu.beeswarm.mod.glossary.page.bee.element.BeeGlossaryPage;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
public class BeeGlossaryPageProvider implements GlossaryPageProvider {

    @Override
    public AbstractGlossaryPage getPage() {
        return new BeeGlossaryPage();
    }

}
