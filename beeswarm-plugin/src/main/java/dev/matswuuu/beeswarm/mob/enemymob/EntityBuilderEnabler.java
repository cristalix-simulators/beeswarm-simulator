package dev.matswuuu.beeswarm.mob.enemymob;

import dev.matswuuu.sprukkit.library.util.WorldUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EntityMonster;
import net.minecraft.server.v1_12_R1.World;
import org.bukkit.Location;
import ru.cristalix.core.network.CorePackage;

public abstract class EntityBuilderEnabler extends EntityMonster {

    @FieldDefaults(level = AccessLevel.PROTECTED)
    public static abstract class EntityBuilderEnablerBuilder<C extends EntityBuilderEnabler, B extends EntityBuilderEnablerBuilder<C, B>> {

        Location spawnLocation;

        public B spawnLocation(Location spawnLocation) {
            this.spawnLocation = spawnLocation;
            return self();
        }

        protected abstract B self();

        public abstract C build();

    }

    protected EntityBuilderEnabler(EntityBuilderEnablerBuilder<?, ?> b) {
        super(WorldUtil.getNMSWorld(b.spawnLocation));
    }

}