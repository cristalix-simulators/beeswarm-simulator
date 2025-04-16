package dev.matswuuu.beeswarm.glossary.provider;

public interface GlossaryPageProvider {

    String getPage();

    Object[] preload();

    Object[] load(String key);

}
