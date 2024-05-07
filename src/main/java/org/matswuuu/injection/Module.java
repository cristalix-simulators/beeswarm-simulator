package org.matswuuu.injection;

import com.google.inject.AbstractModule;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.BeeSwarm;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class Module extends AbstractModule {

    BeeSwarm beeSwarm;

    @Override
    protected void configure() {
        bind(BeeSwarm.class).toInstance(beeSwarm);
    }

}