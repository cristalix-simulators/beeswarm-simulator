package dev.matswuuu.beeswarm.glossary.provider;

import org.springframework.stereotype.Component;

@Component
public class AmuletGlossaryPageProvider implements GlossaryPageProvider {

    @Override
    public String getPage() {
        return "amulet";
    }

    @Override
    public Object[] preload() {
        return new Object[0];
    }

    @Override
    public Object[] load(String key) {
        return new Object[0];
    }

}
