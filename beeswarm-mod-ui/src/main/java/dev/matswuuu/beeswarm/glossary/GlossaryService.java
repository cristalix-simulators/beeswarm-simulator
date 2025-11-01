package dev.matswuuu.beeswarm.glossary;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.glossary.page.amulet.AmuletGlossaryPage;
import dev.matswuuu.beeswarm.glossary.page.bee.BeeGlossaryPage;
import dev.matswuuu.beeswarm.glossary.page.mob.MobGlossaryPage;
import dev.matswuuu.beeswarm.glossary.page.modifier.ItemModifierGlossaryPage;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlossaryService implements Manager {

    GlossaryMenu glossaryMenu = new GlossaryMenu();

    @Override
    public void initialize() {
        addPages(
                new BeeGlossaryPage(),
                new AmuletGlossaryPage(),
                new MobGlossaryPage(),
                new ItemModifierGlossaryPage()
        );
    }

    public void open() {
        glossaryMenu.open();
    }

    public void open(String pageName) {
        glossaryMenu.open(pageName);
    }

    public void open(String pageName, String key) {
        glossaryMenu.open(pageName, key);
    }

    public void addPages(AbstractGlossaryPage... pages) {
        for (val page : pages) {
            glossaryMenu.addPage(page);
        }
    }

    public void load(String pageName, JsonObject jsonObject) {
        val page = glossaryMenu.getPage(pageName);
        page.load(jsonObject);
        page.setLoaded(true);
        glossaryMenu.openPage(page);
    }

}
