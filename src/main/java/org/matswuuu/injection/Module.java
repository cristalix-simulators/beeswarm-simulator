package org.matswuuu.injection;

import com.google.inject.AbstractModule;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.BeeSwarmPlugin;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class Module extends AbstractModule {

    BeeSwarmPlugin beeSwarm;

    @Override
    protected void configure() {
        bind(BeeSwarmPlugin.class).toInstance(beeSwarm);
        bind(GsonManager.class).toInstance(new GsonManager());
    }

}