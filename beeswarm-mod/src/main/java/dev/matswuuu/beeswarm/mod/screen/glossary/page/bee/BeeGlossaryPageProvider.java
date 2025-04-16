package dev.matswuuu.beeswarm.mod.screen.glossary.page.bee;

import dev.matswuuu.beeswarm.mod.screen.glossary.GlossaryService;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.GlossaryPageProvider;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.element.BeeGlossaryPage;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeGlossaryPageProvider implements GlossaryPageProvider {

    BeeService beeService;

    @Override
    public AbstractGlossaryPage<?> getPage() {
        return new BeeGlossaryPage(beeService.getBeeDataMap());
    }

}
