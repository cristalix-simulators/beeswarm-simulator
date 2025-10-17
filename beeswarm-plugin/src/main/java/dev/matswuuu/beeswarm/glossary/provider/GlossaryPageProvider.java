package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.user.data.User;

public interface GlossaryPageProvider {

    String getPage();

    Object load(User gamePlayer);

}
