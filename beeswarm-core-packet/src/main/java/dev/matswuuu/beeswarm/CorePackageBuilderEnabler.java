package dev.matswuuu.beeswarm;

import ru.cristalix.core.network.CorePackage;

public abstract class CorePackageBuilderEnabler extends CorePackage {

    public static abstract class CorePackageBuilderEnablerBuilder<C extends CorePackageBuilderEnabler, B extends CorePackageBuilderEnablerBuilder<C, B>> {

        protected abstract B self();

        public abstract C build();

    }

    protected CorePackageBuilderEnabler(CorePackageBuilderEnablerBuilder<?, ?> b) {
    }

    protected CorePackageBuilderEnabler() {

    }

}