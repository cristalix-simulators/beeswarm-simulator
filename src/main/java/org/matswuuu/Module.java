package org.matswuuu;

import com.google.inject.AbstractModule;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.treat.TreatManager;

public class Module extends AbstractModule {
    @Override
    protected void configure() {
        bind(ItemManager.class);
        bind(TreatManager.class);
    }
}
